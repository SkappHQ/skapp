import {
  Box,
  Collapse,
  IconButton,
  List,
  ListItem,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Link as MuiLink,
  Stack,
  Theme,
  useTheme
} from "@mui/material";
import { ButtonV2, SidebarCloseIcon, SidebarOpenIcon } from "@skapp/skapp-ui";
import { useRouter } from "next/router";
import { JSX, useEffect, useMemo, useState } from "react";
import { useShallow } from "zustand/react/shallow";

import { useAuth } from "~community/auth/providers/AuthProvider";
import { useGetUploadedImage } from "~community/common/api/FileHandleApi";
import { useGetOrganization } from "~community/common/api/OrganizationCreateApi";
import { useGetNotificationSummaryCount } from "~community/common/api/notificationsApi";
import Icon from "~community/common/components/atoms/Icon/Icon";
import NotificationBadge from "~community/common/components/atoms/NotificationBadge/NotificationBadge";
import NotificationDot from "~community/common/components/atoms/NotificationDot/NotificationDot";
import { appModes } from "~community/common/constants/configs";
import ROUTES from "~community/common/constants/routes";
import { appDrawerTestId } from "~community/common/constants/testIds";
import { FileTypes } from "~community/common/enums/CommonEnums";
import useDrawer from "~community/common/hooks/useDrawer";
import {
  MediaQueries,
  useMediaQuery
} from "~community/common/hooks/useMediaQuery";
import { useOrganizationThemeColor } from "~community/common/hooks/useOrganizationThemeColor";
import useSessionData from "~community/common/hooks/useSessionData";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useCommonStore } from "~community/common/stores/commonStore";
import { themeSelector } from "~community/common/theme/themeSelector";
import { IconName } from "~community/common/types/IconTypes";
import { NotificationSummaryType } from "~community/common/types/notificationTypes";
import { CommonStoreTypes } from "~community/common/types/zustand/StoreTypes";
import getDrawerRoutes from "~community/common/utils/getDrawerRoutes";
import { shouldActivateLink } from "~community/common/utils/keyboardUtils";
import useCanViewLeavePolicies from "~community/leave/hooks/useCanViewLeavePolicies";
import useLeavePoliciesEnabled from "~community/leave/hooks/useLeavePoliciesEnabled";
import { useGetOrganizationCalendarStatus } from "~enterprise/common/api/CalendarApi";
import Badge from "~enterprise/common/components/atoms/Badge/Badge";
import { SubmitRequestModalEnums } from "~enterprise/common/enums/Common";
import { useGetEnvironment } from "~enterprise/common/hooks/useGetEnvironment";
import useS3Download from "~enterprise/common/hooks/useS3Download";
import { useCommonEnterpriseStore } from "~enterprise/common/store/commonStore";
import { getTenantId } from "~enterprise/common/utils/tenantUtil";
import ReportUpgradeToCoreModal from "~enterprise/report/components/molecules/ReportUpgradeToCoreModal/ReportUpgradeToCoreModal";

import FullScreenLoader from "../../molecules/FullScreenLoader/FullScreenLoader";
import { StyledDrawer } from "./StyledDrawer";
import {
  DRAWER_ITEM_ICON_SIZE,
  getSelectedDrawerItemColor,
  styles
} from "./styles";

const Drawer = (): JSX.Element => {
  const theme: Theme = useTheme();
  const classes = styles({ theme });

  const translateText = useTranslator("commonComponents", "drawer");
  const translateAria = useTranslator("commonAria", "components", "drawer");

  const router = useRouter();

  const { user } = useAuth();

  const { isFreeTier } = useSessionData();

  const queryMatches = useMediaQuery();
  const isBelow600 = queryMatches(MediaQueries.BELOW_600);

  const environment = useGetEnvironment();

  const { s3FileUrls, downloadS3File } = useS3Download();

  const { handleDrawer, isBelow1024 } = useDrawer();

  const { data: organizationDetails, isLoading: orgLoading } =
    useGetOrganization();

  const organizationLogo = organizationDetails?.results[0]?.organizationLogo;
  const organizationName = organizationDetails?.results[0]?.organizationName;

  const { data: logoUrl, isLoading } = useGetUploadedImage(
    FileTypes.ORGANIZATION_LOGOS,
    organizationLogo,
    false
  );

  const {
    isDrawerExpanded,
    expandedDrawerListItem,
    setExpandedDrawerListItem,
    setOrgData,
    setIsDrawerExpanded
  } = useCommonStore(
    useShallow((state: CommonStoreTypes | any) => ({
      isDrawerExpanded: state.isDrawerExpanded,
      expandedDrawerListItem: state.expandedDrawerListItem,
      setExpandedDrawerListItem: state.setExpandedDrawerListItem,
      setOrgData: state.setOrgData,
      setIsDrawerExpanded: state.setIsDrawerExpanded
    }))
  );

  const { globalLoginMethod } = useCommonEnterpriseStore(
    useShallow((state) => ({
      globalLoginMethod: state.globalLoginMethod
    }))
  );

  const { data: organizationCalendarStatusData } =
    useGetOrganizationCalendarStatus();

  const notificationLeaveCount = useGetNotificationSummaryCount(
    NotificationSummaryType.LEAVE_REQUEST
  );
  const notificationTimesheetCount = useGetNotificationSummaryCount(
    NotificationSummaryType.TIME_ENTRY
  );
  const notificationSignCount = useGetNotificationSummaryCount(
    NotificationSummaryType.ESIGN
  );

  const [orgLogo, setOrgLogo] = useState<string | null>(null);

  const [isReportUpgradeModalOpen, setIsReportUpgradeModalOpen] =
    useState(false);

  const isEnterprise = environment === appModes.ENTERPRISE;

  const canViewLeavePolicies = useCanViewLeavePolicies();

  const { isLeavePoliciesEnabled, isError: isLeavePoliciesConfigError } =
    useLeavePoliciesEnabled(canViewLeavePolicies);

  const drawerRoutes = useMemo(
    () =>
      getDrawerRoutes({
        userRoles: user?.roles,
        tiers: user?.tiers?.length ? user.tiers : user?.tier ? [user.tier] : [],
        isEnterprise,
        globalLoginMethod,
        tenantID: getTenantId(),
        organizationCalendarGoogleStatus:
          organizationCalendarStatusData?.isGoogleCalendarEnabled ?? false,
        organizationCalendarMicrosoftStatus:
          organizationCalendarStatusData?.isMicrosoftCalendarEnabled ?? false,
        notificationLeaveCount,
        notificationTimesheetCount,
        notificationSignCount,
        isLeavePoliciesEnabled,
        isLeavePoliciesConfigError,
        canViewLeavePolicies,
        isFreeTier
      }),
    [
      user,
      isEnterprise,
      globalLoginMethod,
      organizationCalendarStatusData,
      notificationLeaveCount,
      notificationTimesheetCount,
      notificationSignCount,
      isLeavePoliciesEnabled,
      isLeavePoliciesConfigError,
      canViewLeavePolicies,
      isFreeTier
    ]
  );

  const organizationThemeColor = useOrganizationThemeColor();

  const updatedTheme = themeSelector(organizationThemeColor);

  theme.palette = updatedTheme.palette;

  useEffect(() => {
    if (environment === appModes.COMMUNITY) {
      if (logoUrl) setOrgLogo(logoUrl);
    } else if (environment === appModes.ENTERPRISE) {
      setOrgLogo(s3FileUrls[organizationLogo]);
    }
  }, [logoUrl, organizationLogo, s3FileUrls, environment]);

  useEffect(() => {
    if (organizationLogo || !s3FileUrls[organizationLogo]) {
      downloadS3File({ filePath: organizationLogo });
    }
  }, [organizationLogo]);

  const handleListItemButtonClick = (
    id: string,
    hasSubTree: boolean,
    url: string | null
  ) => {
    if (url === ROUTES.REPORT.BASE && isFreeTier) {
      setIsReportUpgradeModalOpen(true);
      isBelow1024 && handleDrawer();
    } else if (!hasSubTree) {
      document.body.setAttribute("tabindex", "-1");
      document.body.focus();
      router.push(url ?? "");
      isBelow1024 && handleDrawer();
    } else {
      // If drawer is collapsed and item has submenus, expand the drawer
      if (!isDrawerExpanded) {
        setIsDrawerExpanded(true);
        // setExpandedDrawerListItem(id);
      } else {
        setExpandedDrawerListItem(expandedDrawerListItem === id ? "" : id);
      }
    }
  };

  useEffect(() => {
    if (organizationDetails?.results[0] && !orgLoading) {
      setOrgData(organizationDetails?.results[0]);
    }
  }, [organizationDetails, orgLoading]);

  const { setSubmitRequestModalType } = useCommonEnterpriseStore(
    useShallow((state) => ({
      setSubmitRequestModalType: state.setSubmitRequestModalType
    }))
  );

  const handleOpenSubmitRequestModal = () => {
    setSubmitRequestModalType(SubmitRequestModalEnums.SUBMIT_REQUEST);
  };

  const handleReportUpgradeModalClose = () => {
    setIsReportUpgradeModalOpen(false);
  };

  if (orgLoading) return <FullScreenLoader />;

  return (
    <StyledDrawer
      variant="permanent"
      anchor="left"
      open={isDrawerExpanded}
      onClose={handleDrawer}
      hideBackdrop={false}
      component="nav"
      aria-label={translateAria(["drawer"])}
      isBelow600={isBelow600}
      isBelow1024={isBelow1024}
    >
      <Stack
        sx={{
          ...classes.drawerContainer(isDrawerExpanded),
          visibility: "visible"
        }}
        id="side-bar"
        role="document"
      >
        <Box sx={classes.imageWrapper(isDrawerExpanded)}>
          {!isLoading && (
            <img
              src={orgLogo || "/logo/logo.png"}
              alt={organizationName ?? "Organization Logo"}
              width={logoUrl ? 0 : 208}
              height={logoUrl ? 0 : 77}
              style={classes.logoImage}
              data-testid={appDrawerTestId.organizationLogo}
              onClick={() => router.push(ROUTES.DASHBOARD.BASE)}
              onKeyDown={(e) => {
                if (shouldActivateLink(e.key)) {
                  e.preventDefault();
                  router.push(ROUTES.DASHBOARD.BASE);
                }
              }}
              tabIndex={0}
              role="button"
            />
          )}
        </Box>
        <List sx={classes.list(isDrawerExpanded)} role="list">
          {drawerRoutes ? (
            drawerRoutes.map((route) => {
              const isExpanded = route?.id === expandedDrawerListItem;
              const hasSubTree = route?.hasSubTree ?? false;
              const routeId = route?.id ?? "";
              const isActiveRoute =
                !hasSubTree && router.pathname.includes(route?.url ?? "");

              return (
                <ListItem
                  disablePadding
                  key={routeId}
                  role="listitem"
                  sx={classes.listItem(isDrawerExpanded)}
                  data-testid={appDrawerTestId.mainRoutes + routeId}
                >
                  <ListItemButton
                    disableRipple
                    sx={classes.listItemButton(isActiveRoute, isDrawerExpanded)}
                    onClick={() =>
                      handleListItemButtonClick(
                        routeId,
                        hasSubTree,
                        route?.url ?? null
                      )
                    }
                    onKeyDown={(e) => {
                      if (shouldActivateLink(e.key)) {
                        e.preventDefault();
                        handleListItemButtonClick(
                          routeId,
                          hasSubTree,
                          route?.url ?? null
                        );
                      }
                    }}
                    aria-expanded={isExpanded}
                    aria-controls={`sub-list-${routeId}`}
                    aria-label={(!isDrawerExpanded && route?.name) || undefined}
                  >
                    <ListItemIcon sx={classes.listItemIcon}>
                      {route?.icon && (
                        <Box sx={{ position: "relative", display: "flex" }}>
                          <route.icon
                            width={DRAWER_ITEM_ICON_SIZE}
                            height={DRAWER_ITEM_ICON_SIZE}
                            color={getSelectedDrawerItemColor(
                              theme,
                              router.pathname,
                              route?.url ?? null
                            )}
                          />
                          <NotificationDot
                            show={
                              route.id === "1" &&
                              notificationTimesheetCount > 0 &&
                              ((hasSubTree && !isExpanded) ||
                                (!hasSubTree && !isDrawerExpanded))
                            }
                          />
                          <NotificationDot
                            show={
                              route.id === "2" &&
                              notificationLeaveCount > 0 &&
                              ((hasSubTree && !isExpanded) ||
                                (!hasSubTree && !isDrawerExpanded))
                            }
                          />
                          <NotificationDot
                            show={
                              route.id === "5" &&
                              notificationSignCount > 0 &&
                              ((hasSubTree && !isExpanded) ||
                                (!hasSubTree && !isDrawerExpanded))
                            }
                          />
                        </Box>
                      )}
                    </ListItemIcon>
                    <Box
                      aria-label={route?.name}
                      sx={classes.listItemContent(isDrawerExpanded)}
                    >
                      <ListItemText
                        primary={route?.name}
                        sx={classes.listItemText(
                          getSelectedDrawerItemColor(
                            theme,
                            router.pathname,
                            route?.url ?? null
                          )
                        )}
                      />
                      {route?.featureBadge && (
                        <Badge text={route.featureBadge} />
                      )}
                      {route?.notificationCount && !hasSubTree && (
                        <NotificationBadge count={route.notificationCount} />
                      )}
                      <ListItemIcon
                        sx={classes.chevronIcons(
                          expandedDrawerListItem,
                          routeId,
                          hasSubTree
                        )}
                      >
                        <Icon
                          name={IconName.DROPDOWN_ARROW_ICON}
                          width="0.625rem"
                          height="0.3125rem"
                          fill={getSelectedDrawerItemColor(
                            theme,
                            router.pathname,
                            route?.url ?? ""
                          )}
                          svgProps={{
                            style: {
                              fill: getSelectedDrawerItemColor(
                                theme,
                                router.pathname,
                                route?.url ?? ""
                              )
                            }
                          }}
                        />
                      </ListItemIcon>
                    </Box>
                  </ListItemButton>

                  {hasSubTree && (
                    <Collapse
                      in={isExpanded && isDrawerExpanded}
                      collapsedSize="0rem"
                      sx={classes.collapse}
                    >
                      <List
                        sx={classes.subList}
                        id={`sub-list-${routeId}`}
                        role="list"
                      >
                        {route?.subTree?.map((subTreeRoute) => {
                          if (!subTreeRoute) return null;
                          const subRoute =
                            subTreeRoute as typeof subTreeRoute & {
                              notificationCount?: number;
                            };

                          return (
                            <ListItem
                              key={subRoute.id}
                              role="listitem"
                              sx={classes.subListItem}
                              onClick={() =>
                                handleListItemButtonClick(
                                  subRoute.id,
                                  subRoute.hasSubTree,
                                  subRoute.url
                                )
                              }
                              onKeyDown={(e) => {
                                if (shouldActivateLink(e.key)) {
                                  e.preventDefault();
                                  handleListItemButtonClick(
                                    subRoute.id,
                                    subRoute.hasSubTree,
                                    subRoute.url
                                  );
                                }
                              }}
                              data-testid={
                                appDrawerTestId.subRoutes + subRoute.id
                              }
                            >
                              <ListItemButton
                                disableRipple
                                sx={classes.subListItemButton(
                                  router.pathname.includes(subRoute?.url ?? "")
                                )}
                                tabIndex={isExpanded ? 0 : -1}
                              >
                                <ListItemText
                                  primary={subRoute.name}
                                  sx={classes.subListItemText(
                                    getSelectedDrawerItemColor(
                                      theme,
                                      router.pathname,
                                      subRoute.url
                                    )
                                  )}
                                />
                                {subRoute?.notificationCount && (
                                  <NotificationBadge
                                    count={subRoute.notificationCount}
                                  />
                                )}
                              </ListItemButton>
                            </ListItem>
                          );
                        })}
                      </List>
                    </Collapse>
                  )}
                </ListItem>
              );
            })
          ) : (
            <></>
          )}
        </List>

        {isDrawerExpanded && (
          <Stack sx={classes.footer}>
            <ButtonV2
              size={"sm"}
              variant={"tertiary"}
              onClick={handleOpenSubmitRequestModal}
              data-testid={appDrawerTestId.getHelpLink}
            >
              {translateText(["getHelp"])}
            </ButtonV2>
          </Stack>
        )}
      </Stack>
      <IconButton
        sx={{
          ...classes.iconBtn(isDrawerExpanded, isBelow1024),
          visibility: "visible"
        }}
        // TO DO: Need to verify why this style affects other places which use this icon
        onClick={handleDrawer}
        data-testid={appDrawerTestId.buttons.drawerToggleBtn}
        aria-label={
          isDrawerExpanded
            ? translateAria(["collapse"])
            : translateAria(["expand"])
        }
      >
        <Box sx={classes.iconToggleBox}>
          {[SidebarCloseIcon, SidebarOpenIcon].map((ToggleIcon, index) => {
            const isVisible = isDrawerExpanded === (index === 0);
            return (
              <Box key={index} sx={classes.iconToggle(isVisible)}>
                <ToggleIcon />
              </Box>
            );
          })}
        </Box>
      </IconButton>
      <ReportUpgradeToCoreModal
        isOpen={isReportUpgradeModalOpen}
        onClose={handleReportUpgradeModalClose}
      />
    </StyledDrawer>
  );
};

export default Drawer;
