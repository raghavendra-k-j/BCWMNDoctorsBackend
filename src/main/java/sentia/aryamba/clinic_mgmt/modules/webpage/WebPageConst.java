package sentia.aryamba.clinic_mgmt.modules.webpage;

public final class WebPageConst {
    private WebPageConst() {
    }

    public static final String TBL_WEBPAGE = "webpage";

    public static final String COL_WEBPAGE_ID = "webpage_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_WEBPAGE_SLUG = "webpage_slug";
    public static final String COL_PAGE_VERSION = "page_version";
    public static final String COL_TITLE = "title";
    public static final String COL_SUBTITLE = "subtitle";
    public static final String COL_CONTENT = "content";
    public static final String COL_CREATED_AT = "created_at";
    public static final String COL_CREATED_BY = "created_by";
    public static final String COL_UPDATED_AT = "updated_at";
    public static final String COL_UPDATED_BY = "updated_by";

    public static final int SLUG_MAX_LEN = 255;
    public static final int TITLE_MAX_LEN = 255;
    public static final int SUBTITLE_MAX_LEN = 255;
    public static final int CONTENT_MAX_LENGTH = 400000;
}
