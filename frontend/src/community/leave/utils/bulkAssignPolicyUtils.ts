import { ParseResult } from "papaparse";

import { createCSV } from "~community/common/utils/bulkUploadUtils";
import {
  CSV_DELIMITER,
  MAX_BULK_ASSIGN_ROWS
} from "~community/leave/constants/leavePolicyConstants";
import {
  BulkAssignCsvError,
  BulkAssignCsvHeaders,
  BulkAssignCsvValidation,
  BulkAssignPolicyPayload,
  BulkAssignPolicyResponse,
  BulkAssignPolicyRow
} from "~community/leave/types/LeavePolicyTypes";

// Spreadsheets evaluate a leading =, +, - or @ as a formula even inside a quoted
// field, so any value starting with one is prefixed with a single quote.
const FORMULA_TRIGGER_REGEX = /^[=+\-@\t\r]/;

const MULTIPLE_WHITESPACE_REGEX = /\s+/g;

// Matches a trailing bracketed hint on a header, such as "(DD/MM/YYYY)".
const HEADER_HINT_REGEX = /\([^()]*\)$/;

export const toCsvRow = (values: string[]): string =>
  values
    .map(
      (value) =>
        `"${value.replace(FORMULA_TRIGGER_REGEX, "'$&").replaceAll('"', '""')}"`
    )
    .join(CSV_DELIMITER);

const toCsvValues = (row: BulkAssignCsvHeaders): string[] => [
  row.employeeEmail,
  row.policyName,
  row.effectiveDate
];

const normalizeHeader = (header: string): string =>
  header.trim().toLowerCase().replaceAll(MULTIPLE_WHITESPACE_REGEX, " ");

const getAcceptedHeaders = (header: string): string[] => [
  normalizeHeader(header),
  normalizeHeader(header.trim().replace(HEADER_HINT_REGEX, ""))
];

const isHeaderMatch = (field: string, header: string): boolean =>
  getAcceptedHeaders(header).includes(normalizeHeader(field));

const findExpectedHeader = (
  field: string,
  headers: BulkAssignCsvHeaders
): string | undefined =>
  toCsvValues(headers).find((header) => isHeaderMatch(field, header));

const getCell = (
  row: Record<string, string | undefined>,
  header: string
): string => {
  const entry = Object.entries(row).find(
    ([rowHeader]) => isHeaderMatch(rowHeader, header)
  );
  return (entry?.[1] ?? "").trim();
};

const getMissingBulkAssignHeaders = (
  fields: string[],
  headers: BulkAssignCsvHeaders
): string[] =>
  toCsvValues(headers).filter(
    (header) => !fields.some((field) => isHeaderMatch(field, header))
  );

const getUnexpectedBulkAssignHeaders = (
  fields: string[],
  headers: BulkAssignCsvHeaders
): string[] => {
  const matchedHeaders = new Set<string>();
  return fields.filter((field) => {
    if (field.trim() === "") {
      return false;
    }
    const header = findExpectedHeader(field, headers);
    if (!header || matchedHeaders.has(header)) {
      return true;
    }
    matchedHeaders.add(header);
    return false;
  });
};

const buildBulkAssignPayload = (
  rows: Record<string, string | undefined>[],
  headers: BulkAssignCsvHeaders
): BulkAssignPolicyPayload => ({
  assignments: rows.map((row) => ({
    employeeEmail: getCell(row, headers.employeeEmail),
    policyName: getCell(row, headers.policyName),
    effectiveDate: getCell(row, headers.effectiveDate)
  }))
});

export const validateBulkAssignCsv = (
  parseResult: ParseResult<Record<string, string>>,
  headers: BulkAssignCsvHeaders
): BulkAssignCsvValidation => {
  const missingColumns = getMissingBulkAssignHeaders(
    parseResult.meta.fields ?? [],
    headers
  );
  if (missingColumns.length > 0) {
    return {
      error: BulkAssignCsvError.MISSING_COLUMNS,
      missingColumns,
      unexpectedColumns: [],
      payload: null
    };
  }

  const unexpectedColumns = getUnexpectedBulkAssignHeaders(
    parseResult.meta.fields ?? [],
    headers
  );
  if (unexpectedColumns.length > 0) {
    return {
      error: BulkAssignCsvError.UNEXPECTED_COLUMNS,
      missingColumns: [],
      unexpectedColumns,
      payload: null
    };
  }

  if (parseResult.errors.length > 0) {
    return {
      error: BulkAssignCsvError.MALFORMED_ROWS,
      missingColumns: [],
      unexpectedColumns: [],
      payload: null
    };
  }

  if (parseResult.data.length === 0) {
    return {
      error: BulkAssignCsvError.EMPTY_FILE,
      missingColumns: [],
      unexpectedColumns: [],
      payload: null
    };
  }

  if (parseResult.data.length > MAX_BULK_ASSIGN_ROWS) {
    return {
      error: BulkAssignCsvError.TOO_MANY_ROWS,
      missingColumns: [],
      unexpectedColumns: [],
      payload: null
    };
  }

  return {
    error: null,
    missingColumns: [],
    unexpectedColumns: [],
    payload: buildBulkAssignPayload(parseResult.data, headers)
  };
};

export const downloadBulkAssignPolicyTemplate = (
  headers: BulkAssignCsvHeaders,
  exampleRow: BulkAssignPolicyRow
): void => {
  const stream = new ReadableStream({
    start(controller) {
      controller.enqueue(toCsvRow(toCsvValues(headers)) + "\n");
      controller.enqueue(toCsvRow(toCsvValues(exampleRow)) + "\n");
      controller.close();
    }
  });
  createCSV(stream, "leave_policy_assignment_template");
};

export const downloadBulkAssignErrorReport = (
  assignmentResult: BulkAssignPolicyResponse,
  headers: BulkAssignCsvHeaders,
  errorHeader: string
): void => {
  const stream = new ReadableStream({
    start(controller) {
      controller.enqueue(
        toCsvRow([...toCsvValues(headers), errorHeader]) + "\n"
      );
      for (const errorLog of assignmentResult.bulkRecordErrorLogs) {
        controller.enqueue(
          toCsvRow([...toCsvValues(errorLog), errorLog.error]) + "\n"
        );
      }
      controller.close();
    }
  });
  createCSV(stream, "leave_policy_assignment_errors");
};
