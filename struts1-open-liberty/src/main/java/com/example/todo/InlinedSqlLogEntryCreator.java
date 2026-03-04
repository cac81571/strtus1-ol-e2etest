package com.example.todo;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.logging.DefaultQueryLogEntryCreator;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SortedMap;

/**
 * datasource-proxy 用のカスタムログフォーマット。
 * 実行 SQL を「パラメータ埋め込み」の 1 行で出力する（マイグレーション比較用）。
 */
public class InlinedSqlLogEntryCreator extends DefaultQueryLogEntryCreator {

    @Override
    public String getLogEntry(ExecutionInfo execInfo, List<QueryInfo> queryInfoList,
                              boolean writeDataSourceName, boolean writeConnectionId, boolean writeIsolation) {
        StringBuilder sb = new StringBuilder();
        for (QueryInfo queryInfo : queryInfoList) {
            String query = queryInfo.getQuery();
            if (query == null) {
                continue;
            }
            String inlined = inlineParameters(query, queryInfo);
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(inlined);
        }
        return sb.toString();
    }

    /**
     * SQL の ? をパラメータ値で置換した 1 行文字列を返す。
     */
    private String inlineParameters(String query, QueryInfo queryInfo) {
        List<List<ParameterSetOperation>> paramsList = queryInfo.getParametersList();
        if (paramsList == null || paramsList.isEmpty()) {
            return query.trim().replaceAll("\\s+", " ");
        }
        SortedMap<String, String> paramMap = getParametersToDisplay(paramsList.get(0));
        if (paramMap == null || paramMap.isEmpty()) {
            return query.trim().replaceAll("\\s+", " ");
        }
        List<String> keys = new ArrayList<String>(paramMap.keySet());
        Collections.sort(keys, new java.util.Comparator<String>() {
            public int compare(String a, String b) {
                try {
                    return Integer.parseInt(a) - Integer.parseInt(b);
                } catch (NumberFormatException e) {
                    return a.compareTo(b);
                }
            }
        });
        String normalized = query.trim().replaceAll("\\s+", " ");
        for (String key : keys) {
            String val = paramMap.get(key);
            if (val == null) {
                val = "NULL";
            } else {
                val = "'" + val.replace("'", "''") + "'";
            }
            normalized = normalized.replaceFirst("\\?", val);
        }
        return normalized;
    }
}
