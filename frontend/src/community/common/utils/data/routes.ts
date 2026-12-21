import {
  ConfigurationsIcon,
  CrmIcon,
  DashboardIcon,
  InvoiceIcon,
  LeaveIcon,
  PeopleIcon,
  PerformanceIcon,
  ProjectsIcon,
  ReportsIcon,
  SettingsIcon,
  SignIcon,
  TimesheetIcon
} from "@skapp/skapp-ui";

import ROUTES from "~community/common/constants/routes";
import {
  AdminTypes,
  EmployeeTypes,
  ManagerTypes,
  RepresentativeTypes,
  SenderTypes
} from "~community/common/types/AuthTypes";

const routes = [
  {
    id: "0",
    name: "Dashboard",
    url: ROUTES.DASHBOARD.BASE,
    icon: DashboardIcon,
    hasSubTree: false,
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      AdminTypes.PEOPLE_ADMIN,
      AdminTypes.LEAVE_ADMIN,
      AdminTypes.ATTENDANCE_ADMIN,
      ManagerTypes.PEOPLE_MANAGER,
      ManagerTypes.LEAVE_MANAGER,
      ManagerTypes.ATTENDANCE_MANAGER,
      EmployeeTypes.PEOPLE_EMPLOYEE,
      EmployeeTypes.LEAVE_EMPLOYEE,
      EmployeeTypes.ATTENDANCE_EMPLOYEE
    ]
  },
  {
    id: "1",
    name: "Timesheet",
    url: ROUTES.TIMESHEET.BASE,
    icon: TimesheetIcon,
    hasSubTree: true,
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      AdminTypes.ATTENDANCE_ADMIN,
      ManagerTypes.ATTENDANCE_MANAGER,
      EmployeeTypes.LEAVE_EMPLOYEE,
      EmployeeTypes.PEOPLE_EMPLOYEE,
      EmployeeTypes.ATTENDANCE_EMPLOYEE
    ],
    subTree: [
      {
        id: "1A",
        name: "My Timesheet",
        url: ROUTES.TIMESHEET.MY_TIMESHEET,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.ATTENDANCE_ADMIN,
          ManagerTypes.ATTENDANCE_MANAGER,
          EmployeeTypes.LEAVE_EMPLOYEE,
          EmployeeTypes.PEOPLE_EMPLOYEE,
          EmployeeTypes.ATTENDANCE_EMPLOYEE
        ]
      },
      {
        id: "1B",
        name: "All Timesheets",
        url: ROUTES.TIMESHEET.ALL_TIMESHEETS,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.ATTENDANCE_ADMIN,
          ManagerTypes.ATTENDANCE_MANAGER
        ]
      }
    ]
  },
  {
    id: "2",
    name: "Leave",
    url: ROUTES.LEAVE.BASE,
    icon: LeaveIcon,
    hasSubTree: true,
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      AdminTypes.PEOPLE_ADMIN,
      AdminTypes.LEAVE_ADMIN,
      AdminTypes.ATTENDANCE_ADMIN,
      ManagerTypes.PEOPLE_MANAGER,
      ManagerTypes.LEAVE_MANAGER,
      ManagerTypes.ATTENDANCE_MANAGER,
      EmployeeTypes.PEOPLE_EMPLOYEE,
      EmployeeTypes.LEAVE_EMPLOYEE,
      EmployeeTypes.ATTENDANCE_EMPLOYEE
    ],
    subTree: [
      {
        id: "2A",
        name: "My Requests",
        url: ROUTES.LEAVE.MY_REQUESTS,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.PEOPLE_ADMIN,
          AdminTypes.LEAVE_ADMIN,
          AdminTypes.ATTENDANCE_ADMIN,
          ManagerTypes.PEOPLE_MANAGER,
          ManagerTypes.LEAVE_MANAGER,
          ManagerTypes.ATTENDANCE_MANAGER,
          EmployeeTypes.PEOPLE_EMPLOYEE,
          EmployeeTypes.LEAVE_EMPLOYEE,
          EmployeeTypes.ATTENDANCE_EMPLOYEE
        ]
      },
      {
        id: "2B",
        name: "All Requests",
        url: ROUTES.LEAVE.LEAVE_REQUESTS,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.LEAVE_ADMIN,
          ManagerTypes.LEAVE_MANAGER
        ]
      },
      {
        id: "2C",
        name: "Leave Entitlements",
        url: ROUTES.LEAVE.LEAVE_ENTITLEMENTS,
        hasSubTree: false,
        requiredAuthLevel: [AdminTypes.SUPER_ADMIN, AdminTypes.LEAVE_ADMIN]
      },
      {
        id: "2D",
        name: "Leave Types",
        url: ROUTES.LEAVE.LEAVE_TYPES,
        hasSubTree: false,
        requiredAuthLevel: [AdminTypes.SUPER_ADMIN, AdminTypes.LEAVE_ADMIN]
      },
      {
        id: "2E",
        name: "Leave Policies",
        url: ROUTES.LEAVE.LEAVE_POLICIES,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.LEAVE_ADMIN,
          AdminTypes.PEOPLE_ADMIN
        ]
      }
    ]
  },
  {
    id: "3",
    name: "People",
    url: ROUTES.PEOPLE.BASE,
    icon: PeopleIcon,
    hasSubTree: true,
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      AdminTypes.PEOPLE_ADMIN,
      ManagerTypes.PEOPLE_MANAGER,
      EmployeeTypes.LEAVE_EMPLOYEE,
      EmployeeTypes.PEOPLE_EMPLOYEE,
      EmployeeTypes.ATTENDANCE_EMPLOYEE
    ],
    subTree: [
      {
        id: "3A",
        name: "Directory",
        url: ROUTES.PEOPLE.DIRECTORY,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.PEOPLE_ADMIN,
          ManagerTypes.PEOPLE_MANAGER,
          EmployeeTypes.LEAVE_EMPLOYEE,
          EmployeeTypes.PEOPLE_EMPLOYEE,
          EmployeeTypes.ATTENDANCE_EMPLOYEE
        ]
      },
      {
        id: "3B",
        name: "Teams",
        url: ROUTES.PEOPLE.TEAMS,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.PEOPLE_ADMIN,
          ManagerTypes.PEOPLE_MANAGER
        ]
      },
      {
        id: "3C",
        name: "Job Families",
        url: ROUTES.PEOPLE.JOB_FAMILY,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.PEOPLE_ADMIN,
          ManagerTypes.PEOPLE_MANAGER
        ]
      },
      {
        id: "3D",
        name: "Holidays",
        url: ROUTES.PEOPLE.HOLIDAYS,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.PEOPLE_ADMIN,
          ManagerTypes.PEOPLE_MANAGER
        ]
      }
    ]
  },
  {
    id: "11",
    name: "Performance",
    url: ROUTES.PERFORMANCE.BASE,
    icon: PerformanceIcon,
    hasSubTree: true,
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      AdminTypes.PEOPLE_ADMIN,
      ManagerTypes.PEOPLE_MANAGER,
      EmployeeTypes.PEOPLE_EMPLOYEE
    ],
    subTree: [
      {
        id: "11A",
        name: "Appraisals",
        url: ROUTES.PERFORMANCE.APPRAISALS,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.PEOPLE_ADMIN,
          ManagerTypes.PEOPLE_MANAGER,
          EmployeeTypes.PEOPLE_EMPLOYEE
        ]
      },
      {
        id: "11B",
        name: "Cycles",
        url: ROUTES.PERFORMANCE.CYCLES,
        hasSubTree: false,
        requiredAuthLevel: [AdminTypes.SUPER_ADMIN, AdminTypes.PEOPLE_ADMIN]
      },
      {
        id: "11C",
        name: "Templates",
        url: ROUTES.PERFORMANCE.TEMPLATES,
        hasSubTree: false,
        requiredAuthLevel: [AdminTypes.SUPER_ADMIN, AdminTypes.PEOPLE_ADMIN]
      }
    ]
  },
  {
    id: "4",
    name: "CRM",
    url: ROUTES.CRM.BASE,
    icon: CrmIcon,
    hasSubTree: true,
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      AdminTypes.CRM_ADMIN,
      ManagerTypes.CRM_SALES_MANAGER,
      RepresentativeTypes.CRM_SALES_REPRESENTATIVE
    ],
    subTree: [
      {
        id: "4A",
        name: "Contacts",
        url: ROUTES.CRM.CONTACTS,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.CRM_ADMIN,
          ManagerTypes.CRM_SALES_MANAGER,
          RepresentativeTypes.CRM_SALES_REPRESENTATIVE
        ]
      },
      {
        id: "4B",
        name: "Companies",
        url: ROUTES.CRM.COMPANIES,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.CRM_ADMIN,
          ManagerTypes.CRM_SALES_MANAGER,
          RepresentativeTypes.CRM_SALES_REPRESENTATIVE
        ]
      },
      {
        id: "4C",
        name: "Deals",
        url: ROUTES.CRM.DEALS,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.CRM_ADMIN,
          ManagerTypes.CRM_SALES_MANAGER,
          RepresentativeTypes.CRM_SALES_REPRESENTATIVE
        ]
      },
      {
        id: "4E",
        name: "Activities",
        url: ROUTES.CRM.ACTIVITIES,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.CRM_ADMIN,
          ManagerTypes.CRM_SALES_MANAGER,
          RepresentativeTypes.CRM_SALES_REPRESENTATIVE
        ]
      }
    ]
  },
  {
    id: "5",
    name: "Sign",
    url: ROUTES.SIGN.BASE,
    icon: SignIcon,
    hasSubTree: true,
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      EmployeeTypes.ESIGN_EMPLOYEE,
      AdminTypes.ESIGN_ADMIN,
      SenderTypes.ESIGN_SENDER
    ],
    subTree: [
      {
        id: "5A",
        name: "Inbox",
        url: ROUTES.SIGN.INBOX,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.ESIGN_ADMIN,
          SenderTypes.ESIGN_SENDER,
          EmployeeTypes.ESIGN_EMPLOYEE
        ]
      },
      {
        id: "5B",
        name: "Sent",
        url: ROUTES.SIGN.SENT,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          SenderTypes.ESIGN_SENDER,
          AdminTypes.ESIGN_ADMIN
        ]
      },
      {
        id: "5C",
        name: "Templates",
        url: ROUTES.SIGN.TEMPLATE,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          SenderTypes.ESIGN_SENDER,
          AdminTypes.ESIGN_ADMIN
        ]
      },
      {
        id: "5D",
        name: "Contacts",
        url: ROUTES.SIGN.CONTACTS,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          SenderTypes.ESIGN_SENDER,
          AdminTypes.ESIGN_ADMIN
        ]
      }
    ]
  },
  {
    id: "6",
    name: "Projects",
    url: ROUTES.PROJECTS.BASE,
    icon: ProjectsIcon,
    hasSubTree: true,
    // badge: "New",
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      AdminTypes.PEOPLE_ADMIN,
      AdminTypes.LEAVE_ADMIN,
      AdminTypes.ATTENDANCE_ADMIN,
      ManagerTypes.PEOPLE_MANAGER,
      ManagerTypes.LEAVE_MANAGER,
      ManagerTypes.ATTENDANCE_MANAGER,
      EmployeeTypes.PEOPLE_EMPLOYEE,
      EmployeeTypes.LEAVE_EMPLOYEE,
      EmployeeTypes.ATTENDANCE_EMPLOYEE
    ],
    subTree: [
      {
        id: "6A",
        name: "All Projects",
        url: ROUTES.PROJECTS.BASE,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          AdminTypes.PEOPLE_ADMIN,
          AdminTypes.LEAVE_ADMIN,
          AdminTypes.ATTENDANCE_ADMIN,
          ManagerTypes.PEOPLE_MANAGER,
          ManagerTypes.LEAVE_MANAGER,
          ManagerTypes.ATTENDANCE_MANAGER,
          EmployeeTypes.PEOPLE_EMPLOYEE,
          EmployeeTypes.LEAVE_EMPLOYEE,
          EmployeeTypes.ATTENDANCE_EMPLOYEE
        ]
      },
      {
        id: "6B",
        name: "Guest Users",
        url: ROUTES.PROJECTS.GUESTS,
        hasSubTree: false,
        requiredAuthLevel: [AdminTypes.SUPER_ADMIN, AdminTypes.PM_ADMIN]
      }
    ]
  },
  {
    id: "7",
    name: "Invoices",
    url: ROUTES.INVOICE.BASE,
    icon: InvoiceIcon,
    hasSubTree: true,
    requiredAuthLevel: [AdminTypes.SUPER_ADMIN, ManagerTypes.INVOICE_MANAGER],
    subTree: [
      {
        id: "7A",
        name: "All Invoices",
        url: ROUTES.INVOICE.ALL_INVOICES,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          ManagerTypes.INVOICE_MANAGER
        ]
      },
      {
        id: "7B",
        name: "Customers",
        url: ROUTES.INVOICE.CUSTOMERS.BASE,
        hasSubTree: false,
        requiredAuthLevel: [
          AdminTypes.SUPER_ADMIN,
          ManagerTypes.INVOICE_MANAGER
        ]
      },
      {
        id: "7C",
        name: "Time Approvals",
        url: ROUTES.INVOICE.TIME_APPROVALS.BASE,
        hasSubTree: false,
        requiredAuthLevel: [AdminTypes.INVOICE_ADMIN]
      }
    ]
  },
  {
    id: "8",
    name: "Reports",
    url: ROUTES.REPORT.BASE,
    icon: ReportsIcon,
    hasSubTree: false,
    badge: "New",
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      AdminTypes.PEOPLE_ADMIN,
      AdminTypes.ATTENDANCE_ADMIN,
      AdminTypes.LEAVE_ADMIN
    ]
  },
  {
    id: "9",
    name: "Configurations",
    url: ROUTES.CONFIGURATIONS.BASE,
    icon: ConfigurationsIcon,
    hasSubTree: false,
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      AdminTypes.ATTENDANCE_ADMIN,
      AdminTypes.INVOICE_ADMIN,
      AdminTypes.ESIGN_ADMIN,
      AdminTypes.PEOPLE_ADMIN,
      AdminTypes.LEAVE_ADMIN,
      AdminTypes.CRM_ADMIN
    ]
  },
  {
    id: "10",
    name: "Settings",
    url: ROUTES.SETTINGS.BASE,
    icon: SettingsIcon,
    hasSubTree: false,
    requiredAuthLevel: [
      AdminTypes.SUPER_ADMIN,
      AdminTypes.PEOPLE_ADMIN,
      AdminTypes.LEAVE_ADMIN,
      AdminTypes.ATTENDANCE_ADMIN,
      ManagerTypes.PEOPLE_MANAGER,
      ManagerTypes.LEAVE_MANAGER,
      ManagerTypes.ATTENDANCE_MANAGER,
      EmployeeTypes.PEOPLE_EMPLOYEE,
      EmployeeTypes.LEAVE_EMPLOYEE,
      EmployeeTypes.ATTENDANCE_EMPLOYEE
    ],
    subTree: []
  }
];

export default routes;
