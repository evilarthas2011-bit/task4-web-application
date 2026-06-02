package com.kuleshov.task4.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@WebFilter(urlPatterns = "/*")
public class XssFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        chain.doFilter(new XssRequestWrapper((HttpServletRequest) request), response);
    }

    @Override
    public void destroy() {}

    private static class XssRequestWrapper extends HttpServletRequestWrapper {
        private static final Pattern[] PATTERNS = new Pattern[]{
                Pattern.compile("<script>(.*?)</script>", Pattern.CASE_INSENSITIVE),
                Pattern.compile("src[\r\n]*=[\r\n]*\\\'(.*?)\\\'", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
                Pattern.compile("src[\r\n]*=[\r\n]*\\\"(.*?)\\\"", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
                Pattern.compile("</script>", Pattern.CASE_INSENSITIVE),
                Pattern.compile("<script(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
                Pattern.compile("eval\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
                Pattern.compile("expression\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
                Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
                Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
                Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL)
        };

        public XssRequestWrapper(HttpServletRequest request) {
            super(request);
        }

        @Override
        public String getParameter(String name) {
            return stripXss(super.getParameter(name));
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) {
                return null;
            }
            int length = values.length;
            String[] encodedValues = new String[length];
            for (int i = 0; i < length; i++) {
                encodedValues[i] = stripXss(values[i]);
            }
            return encodedValues;
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            Map<String, String[]> primaryMap = super.getParameterMap();
            if (primaryMap == null) {
                return null;
            }
            Map<String, String[]> correctedMap = new HashMap<>();
            for (Map.Entry<String, String[]> entry : primaryMap.entrySet()) {
                String[] values = entry.getValue();
                if (values != null) {
                    int length = values.length;
                    String[] cleanValues = new String[length];
                    for (int i = 0; i < length; i++) {
                        cleanValues[i] = stripXss(values[i]);
                    }
                    correctedMap.put(entry.getKey(), cleanValues);
                } else {
                    correctedMap.put(entry.getKey(), null);
                }
            }
            return correctedMap;
        }

        private String stripXss(String value) {
            if (value == null) {
                return null;
            }
            String cleanValue = value;
            for (Pattern scriptPattern : PATTERNS) {
                cleanValue = scriptPattern.matcher(cleanValue).replaceAll("");
            }
            return cleanValue;
        }
    }
}
