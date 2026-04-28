package br.com.nt_consult.book_api.utils;

import static java.util.Objects.nonNull;

public class StringUtils {

    public static String valueOrDefault(Object value) {
        return valueOrDefault(value, "Não Informado");
    }

    public static String valueOrDefault(Object value, String defaultMessage) {
        return ((nonNull(value) && !org.apache.commons.lang3.StringUtils.isBlank(value.toString())) ?  value.toString() : defaultMessage);
    }

}
