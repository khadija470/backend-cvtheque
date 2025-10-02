package com.aconids.cvtheque.iam.services.interfaces;

import java.util.List;

public interface IIdentityApplicationManagementService {
    void updateRemoteApplicationPermissions(String applicationName, List<String> permissions);
}
