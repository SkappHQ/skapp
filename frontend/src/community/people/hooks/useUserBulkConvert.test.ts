import { AccountStatus } from "~community/leave/types/LeaveTypes";
import { SystemPermissionTypes } from "~community/people/types/AddNewResourceTypes";
import { RelationshipTypes } from "~community/people/types/EmployeeTypes";

import useUserBulkConvert from "./useUserBulkConvert";

const baseExpectedUser = {
  teams: null,
  title: null,
  middleName: undefined,
  addressLine1: undefined,
  addressLine2: undefined,
  country: undefined,
  personalEmail: undefined,
  workEmail: undefined,
  gender: undefined,
  phone: null,
  identificationNo: undefined,
  permission: SystemPermissionTypes.EMPLOYEES,
  timeZone: null,
  workLocation: null,
  businessUnit: null,
  primaryManager: undefined,
  accountStatus: AccountStatus.PENDING,
  employmentAllocation: null,
  eeo: null,
  employeePersonalInfo: {
    city: undefined,
    state: undefined,
    postalCode: undefined,
    birthDate: undefined,
    maritalStatus: null,
    nationality: undefined,
    nin: undefined,
    ethnicity: null,
    ssn: undefined,
    socialMediaDetails: {
      facebook: undefined,
      x: undefined,
      linkedIn: undefined,
      instagram: undefined
    },
    bloodGroup: null,
    extraInfo: {
      allergies: undefined,
      dietaryRestrictions: undefined,
      tShirtSize: undefined
    },
    passportNo: undefined
  },
  employeePeriod: {
    startDate: undefined,
    endDate: undefined
  },
  employeeEmergency: {
    name: undefined,
    emergencyRelationship: null,
    contactNo: null,
    isPrimary: true
  },
  employeeType: null,
  employeeProgression: {
    employmentType: null,
    startDate: null,
    endDate: null,
    isCurrent: true
  }
};

describe("useUserBulkConvert", () => {
  const { convertUsers } = useUserBulkConvert();

  it("should convert users correctly with valid data", () => {
    const mockUsers = [
      {
        firstName: "John",
        lastName: "Doe",
        jobFamily: "Engineering",
        jobTitle: "Software Engineer",
        contactNoDialCode: "+1",
        contactNo: "1234567890",
        emergencyRelationship: "Spouse",
        employeeType: "FULL_TIME",
        joinedDate: "2023-01-01",
        careerProgressionStartDate: "2023-01-15"
      }
    ];

    const result = convertUsers(mockUsers);

    expect(result).toEqual([
      {
        ...baseExpectedUser,
        firstName: "John",
        lastName: "Doe",
        joinedDate: "2023-01-01",
        employeeEmergency: {
          ...baseExpectedUser.employeeEmergency,
          emergencyRelationship: RelationshipTypes.SPOUSE,
          contactNo: "1 1234567890"
        },
        employeeType: "FULL_TIME",
        jobFamily: "Engineering",
        jobTitle: "Software Engineer",
        employeeProgression: {
          ...baseExpectedUser.employeeProgression,
          employmentType: "FULL_TIME",
          startDate: "2023-01-15"
        }
      }
    ]);
  });

  it("should handle users with missing optional fields", () => {
    const mockUsers = [
      {
        firstName: "Jane",
        lastName: "Smith",
        jobFamily: "HR",
        jobTitle: "HR Manager",
        joinedDate: "2023-02-01"
      }
    ];

    const result = convertUsers(mockUsers);

    expect(result).toEqual([
      {
        ...baseExpectedUser,
        firstName: "Jane",
        lastName: "Smith",
        joinedDate: "2023-02-01",
        jobFamily: "HR",
        jobTitle: "HR Manager"
      }
    ]);
  });

  it("should return an empty array when no users are provided", () => {
    const result = convertUsers([]);
    expect(result).toEqual([]);
  });

  it("should handle users with invalid job family or title", () => {
    const mockUsers = [
      {
        firstName: "Invalid",
        lastName: "User",
        jobFamily: "NonExistent",
        jobTitle: "NonExistent",
        joinedDate: "2023-03-01"
      }
    ];

    const result = convertUsers(mockUsers);

    expect(result).toEqual([
      {
        ...baseExpectedUser,
        firstName: "Invalid",
        lastName: "User",
        joinedDate: "2023-03-01",
        jobFamily: "NonExistent",
        jobTitle: "NonExistent"
      }
    ]);
  });
});
