package com.liar.mca.utils;

import com.liar.mca.dto.ComResultDto;
import com.liar.mca.enums.LogLevel;
import lombok.extern.slf4j.Slf4j;

import java.io.PrintWriter;
import java.io.StringWriter;

@Slf4j
public class LogUtil {

    public static String getStackTrace(Exception e) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);

        return sw.toString();
    }

    public static void handlerCommonLogging(ComResultDto resultDto, Exception exception) {
        if (resultDto.getStatus() >= 500) {
            log.error("[Exception] [Stack Trace : {}]", getStackTrace(exception));
        } else {
            log.debug("[Exception] [Stack Trace : {}]", getStackTrace(exception));
        }
    }
}
