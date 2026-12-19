package com.github.bestheroz.standard.context.filter.compression;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.util.zip.GZIPOutputStream;

/**
 * gzip response compression filter (Jakarta Servlet replacement for com.github.ziplet CompressingFilter, which has no Jakarta release).
 */
public class CompressingFilter extends OncePerRequestFilter {
    private static final String GZIP = "gzip";

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain) throws ServletException, IOException {
        if (!StringUtils.containsIgnoreCase(request.getHeader(HttpHeaders.ACCEPT_ENCODING), GZIP) || "HEAD".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }
        final GzipResponseWrapper wrapper = new GzipResponseWrapper(response);
        try {
            filterChain.doFilter(request, wrapper);
        } finally {
            wrapper.finish();
        }
    }

    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return true;
    }

    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    private static final class GzipResponseWrapper extends HttpServletResponseWrapper {
        private GzipServletOutputStream gzipOutputStream;
        private PrintWriter writer;

        GzipResponseWrapper(final HttpServletResponse response) {
            super(response);
            response.addHeader(HttpHeaders.VARY, HttpHeaders.ACCEPT_ENCODING);
        }

        @Override
        public ServletOutputStream getOutputStream() throws IOException {
            if (this.writer != null) {
                throw new IllegalStateException("getWriter() has already been called");
            }
            return this.getGzipOutputStream();
        }

        @Override
        public PrintWriter getWriter() throws IOException {
            if (this.writer == null) {
                if (this.gzipOutputStream != null) {
                    throw new IllegalStateException("getOutputStream() has already been called");
                }
                this.writer = new PrintWriter(new OutputStreamWriter(this.getGzipOutputStream(), Charset.forName(this.getCharacterEncoding())));
            }
            return this.writer;
        }

        @Override
        public void setContentLength(final int len) {
            // compressed length differs from the original length
        }

        @Override
        public void setContentLengthLong(final long len) {
            // compressed length differs from the original length
        }

        @Override
        public void setHeader(final String name, final String value) {
            if (!HttpHeaders.CONTENT_LENGTH.equalsIgnoreCase(name)) {
                super.setHeader(name, value);
            }
        }

        @Override
        public void addHeader(final String name, final String value) {
            if (!HttpHeaders.CONTENT_LENGTH.equalsIgnoreCase(name)) {
                super.addHeader(name, value);
            }
        }

        @Override
        public void flushBuffer() throws IOException {
            if (this.writer != null) {
                this.writer.flush();
            }
            if (this.gzipOutputStream != null) {
                this.gzipOutputStream.flush();
            }
            super.flushBuffer();
        }

        @Override
        public void reset() {
            if (this.gzipOutputStream != null) {
                throw new IllegalStateException("Response body has already been compressed");
            }
            super.reset();
            super.addHeader(HttpHeaders.VARY, HttpHeaders.ACCEPT_ENCODING);
        }

        private GzipServletOutputStream getGzipOutputStream() throws IOException {
            if (this.gzipOutputStream == null) {
                super.setHeader(HttpHeaders.CONTENT_ENCODING, GZIP);
                this.gzipOutputStream = new GzipServletOutputStream(super.getOutputStream());
            }
            return this.gzipOutputStream;
        }

        void finish() throws IOException {
            if (this.writer != null) {
                this.writer.close();
            } else if (this.gzipOutputStream != null) {
                this.gzipOutputStream.close();
            }
        }
    }

    private static final class GzipServletOutputStream extends ServletOutputStream {
        private final ServletOutputStream original;
        private final GZIPOutputStream gzip;
        private boolean closed;

        GzipServletOutputStream(final ServletOutputStream original) throws IOException {
            this.original = original;
            this.gzip = new GZIPOutputStream(original, true);
        }

        @Override
        public void write(final int b) throws IOException {
            this.gzip.write(b);
        }

        @Override
        public void write(final byte[] b, final int off, final int len) throws IOException {
            this.gzip.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            if (!this.closed) {
                this.gzip.flush();
            }
        }

        @Override
        public void close() throws IOException {
            if (!this.closed) {
                this.closed = true;
                this.gzip.finish();
                this.original.flush();
            }
        }

        @Override
        public boolean isReady() {
            return this.original.isReady();
        }

        @Override
        public void setWriteListener(final WriteListener writeListener) {
            this.original.setWriteListener(writeListener);
        }
    }
}
