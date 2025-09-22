package com.aconids.cvtheque.iam.dto;

import java.util.ArrayList;
public class GetGroupsResponse {
    public int totalResults;
    public int startIndex;
    public int itemsPerPage;
    public ArrayList<String> schemas;
    public ArrayList<Group> Resources;
    public static class Group {
        private String displayName;

        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }
    }
}
