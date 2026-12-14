package ru.gazprom.log.masking;

import ru.gazprom.log.configuration.properties.LogProperties;

import java.util.*;

public class HeaderMasker {

    private final Set<String> maskedHeaders = new HashSet<>();

    public HeaderMasker(LogProperties logProperties) {
        maskedHeaders.addAll(Set.of(
                "authorization",
                "proxy-authorization",
                "cookie",
                "set-cookie",
                "x-api-key"
        ));

        for (String name: logProperties.getMaskedHeaders()) {
            maskedHeaders.add(name.toLowerCase(Locale.ROOT));
        }
    }

    public Map<String, List<String>> mask(Map<String, List<String>> headers) {
        Map<String, List<String>> result = new HashMap<>();

        headers.forEach((name, values) -> {
            boolean sensitive = maskedHeaders.contains(name.toLowerCase(Locale.ROOT));

            result.put(name, sensitive ? List.of("***") : new ArrayList<>(values));
        });

        return result;
    }
}
