package com.github.bestheroz.standard.context.filter.https;

import org.springframework.web.filter.GenericFilterBean;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class HttpsFilter extends GenericFilterBean {

    @Override
    public void doFilter(final ServletRequest request, final ServletResponse response, final FilterChain chain) throws IOException, ServletException {
        final HttpsRequestWrapper httpsRequest = new HttpsRequestWrapper((HttpServletRequest) request);
        httpsRequest.setResponse((HttpServletResponse) response);
        chain.doFilter(httpsRequest, response);
    }
}
