package top.wyhao.cmn.workflow.api.query;

public record TaskQuery(long page, long pageSize, String businessType, String keyword) {

    public TaskQuery {
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1) {
            pageSize = 10;
        }
    }
}
