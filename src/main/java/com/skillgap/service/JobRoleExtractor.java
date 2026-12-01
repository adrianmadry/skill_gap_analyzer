package com.skillgap.service;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.skillgap.entity.enums.JobRoleTag;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobRoleExtractor {

    private final RoleDictionaryLoader roleDictionaryLoader;
    private Map<JobRoleTag, List<Pattern>> rolePatterns;

    @PostConstruct
    public void init() {
        Map<JobRoleTag, List<String>> dictionary = roleDictionaryLoader.getRoleDictionary();

        this.rolePatterns = dictionary.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .map(this::normalizeTitle)
                                .filter(alias -> !alias.isBlank())
                                .map(this::compileAliasPattern)
                                .toList()
                ));
    }


    public JobRoleTag matchRole(String jobTitle) {
        if (jobTitle == null || jobTitle.isBlank()) {
            return JobRoleTag.OTHER;
        }

        String normalizedTitle = normalizeTitle(jobTitle);

        return rolePatterns.entrySet().stream()
                .map(entry -> {
                    long hits = entry.getValue().stream()
                            .filter(pattern -> pattern.matcher(normalizedTitle).find())
                            .count();
                    return Map.entry(entry.getKey(), hits);
                })
                .filter(entry -> entry.getValue() > 0)
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(JobRoleTag.OTHER);

    }

    private String normalizeTitle(String input) {
        if (input == null) {
            return "";
        }
        return input
            .replaceAll("[\\u2013\\u2014]", "-")
            .replaceAll("(?<=\\p{L})_(?=\\p{L})", "/")
            .replaceAll("(?<=\\p{L})&|&(?=\\p{L})", " & ")
            .replaceAll("\\s*-\\s*", "-")
            .replaceAll("\\s*/\\s*", "/")
            .replaceAll("\\s+", " ")
            .trim();
    }

    private Pattern compileAliasPattern(String rawAlias) {
        String alias = normalizeTitle(rawAlias);
        boolean isPrefixStem = alias.endsWith("*");
        if (isPrefixStem) {
            alias = alias.substring(0, alias.length() - 1).trim();
        }
        String quoted = Pattern.quote(alias);

        String prefix = (!alias.isEmpty() && Character.isLetterOrDigit(alias.charAt(0)))
            ? "(?<![\\p{L}\\p{N}_+#])"
            : "";
            
        String suffix = isPrefixStem ? "" : "(?![\\p{L}\\p{N}_+#])";

        return Pattern.compile(prefix + quoted + suffix, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

}
