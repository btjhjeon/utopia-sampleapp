package com.github.bestheroz.standard.context.message;

import com.github.bestheroz.standard.common.util.MyMapperUtils;
import com.google.gson.Gson;
import com.google.gson.JsonIOException;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractGenericHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Custom Gson message converter that extends AbstractGenericHttpMessageConverter
 * for proper MockMvc compatibility in Spring 6.2+.
 */
public class MessageConverterContext extends AbstractGenericHttpMessageConverter<Object> {
    private final Gson gson;

    public MessageConverterContext() {
        super(MediaType.APPLICATION_JSON, new MediaType("application", "*+json"));
        this.gson = MyMapperUtils.getGsonObject();
        setDefaultCharset(StandardCharsets.UTF_8);
    }

    @Override
    protected boolean supports(Class<?> clazz) {
        return true;
    }

    @Override
    protected Object readInternal(Class<?> clazz, HttpInputMessage inputMessage) throws IOException, HttpMessageNotReadableException {
        return readTypeToken(clazz, inputMessage);
    }

    @Override
    public Object read(Type type, Class<?> contextClass, HttpInputMessage inputMessage) throws IOException, HttpMessageNotReadableException {
        return readTypeToken(type, inputMessage);
    }

    private Object readTypeToken(Type type, HttpInputMessage inputMessage) throws IOException {
        Charset charset = getCharset(inputMessage);
        try (Reader reader = new InputStreamReader(inputMessage.getBody(), charset)) {
            return this.gson.fromJson(reader, type);
        } catch (JsonIOException ex) {
            throw new HttpMessageNotReadableException("Could not read JSON: " + ex.getMessage(), ex, inputMessage);
        }
    }

    @Override
    protected void writeInternal(Object object, Type type, HttpOutputMessage outputMessage) throws IOException, HttpMessageNotWritableException {
        Charset charset = getCharset(outputMessage);
        OutputStream outputStream = outputMessage.getBody();
        try (Writer writer = new OutputStreamWriter(outputStream, charset)) {
            if (type != null) {
                this.gson.toJson(object, type, writer);
            } else {
                this.gson.toJson(object, writer);
            }
        } catch (JsonIOException ex) {
            throw new HttpMessageNotWritableException("Could not write JSON: " + ex.getMessage(), ex);
        }
    }

    private Charset getCharset(HttpInputMessage message) {
        MediaType contentType = message.getHeaders().getContentType();
        if (contentType != null && contentType.getCharset() != null) {
            return contentType.getCharset();
        }
        return StandardCharsets.UTF_8;
    }

    private Charset getCharset(HttpOutputMessage message) {
        MediaType contentType = message.getHeaders().getContentType();
        if (contentType != null && contentType.getCharset() != null) {
            return contentType.getCharset();
        }
        return StandardCharsets.UTF_8;
    }
}
