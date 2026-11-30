import { useQuery, useQueryClient } from "@tanstack/react-query";

import useDebounce from "~community/common/hooks/useDebounce";

import {
  prefetchDomainAvailability,
  useDomainAvailabilityQuery
} from "../api/authV2Api";
import {
  DOMAIN_CHECK_DEBOUNCE_MS,
  DOMAIN_MAX_LENGTH,
  MAX_DOMAIN_SUGGESTIONS
} from "../constants/authV2Constants";
import { DomainAvailability } from "../enums/authV2Enums";
import { isValidDomain } from "../utils/domainUtils";

const SUGGESTION_SUFFIXES = ["hq", "team", "app", "co", "inc"];

const buildSuggestionCandidates = (domain: string): string[] =>
  SUGGESTION_SUFFIXES.map(
    (suffix) =>
      `${domain.slice(0, DOMAIN_MAX_LENGTH - suffix.length - 1)}-${suffix}`
  );

/**
 * Debounced availability check for every domain value, plus up to two
 * available alternatives when the domain is taken.
 */
const useDomainAvailability = (domain: string) => {
  const queryClient = useQueryClient();

  const debouncedDomain = useDebounce(domain, DOMAIN_CHECK_DEBOUNCE_MS);
  const isFormatValid = isValidDomain(debouncedDomain);
  const isSettling = domain !== debouncedDomain;

  const { data, isFetching, isError } = useDomainAvailabilityQuery(
    debouncedDomain,
    isFormatValid
  );

  const isTaken = !isSettling && data?.isAvailable === false;

  const { data: suggestions = [] } = useQuery({
    queryKey: ["authV2", "domainSuggestions", debouncedDomain],
    queryFn: async () => {
      const results = await Promise.allSettled(
        buildSuggestionCandidates(debouncedDomain).map((candidate) =>
          prefetchDomainAvailability(queryClient, candidate)
        )
      );

      return results
        .filter(
          (result) => result.status === "fulfilled" && result.value.isAvailable
        )
        .map((result) =>
          result.status === "fulfilled" ? result.value.domain : ""
        )
        .slice(0, MAX_DOMAIN_SUGGESTIONS);
    },
    enabled: isTaken,
    staleTime: 30_000
  });

  const getStatus = (): DomainAvailability => {
    if (!domain) return DomainAvailability.IDLE;
    if (!isValidDomain(domain)) return DomainAvailability.INVALID;
    if (isSettling || isFetching || !data) {
      return isError ? DomainAvailability.IDLE : DomainAvailability.CHECKING;
    }

    return data.isAvailable
      ? DomainAvailability.AVAILABLE
      : DomainAvailability.TAKEN;
  };

  return { status: getStatus(), suggestions: isTaken ? suggestions : [] };
};

export default useDomainAvailability;
