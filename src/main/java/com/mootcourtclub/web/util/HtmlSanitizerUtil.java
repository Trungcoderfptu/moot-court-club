package com.mootcourtclub.web.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;

import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Tiện ích lọc sạch mã độc XSS trong nội dung HTML từ Quill Editor và trang Giới thiệu (QA-08).
 */
public final class HtmlSanitizerUtil {

    private static final String BASE_URI = "https://mootcourtclub.local";
    private static final Pattern SAFE_QUILL_CLASS = Pattern.compile(
            "^ql-(align-(center|right|justify|left)|indent-[1-8])$"
    );

    private static final Safelist QUILL_SAFELIST = buildQuillSafelist();

    private HtmlSanitizerUtil() {
    }

    private static Safelist buildQuillSafelist() {
        Safelist safelist = new Safelist()
                .addTags(
                        "p", "br", "hr",
                        "h1", "h2", "h3", "h4", "h5", "h6",
                        "strong", "b", "em", "i", "u", "s", "del", "sub", "sup",
                        "blockquote", "pre", "code",
                        "ul", "ol", "li",
                        "a", "img", "span", "div",
                        "table", "thead", "tbody", "tr", "th", "td"
                )
                .addAttributes("a", "href", "title", "target", "rel")
                .addProtocols("a", "href", "http", "https", "mailto")
                .addAttributes("img", "src", "alt", "title", "width", "height")
                .addProtocols("img", "src", "http", "https")
                .preserveRelativeLinks(true);

        String[] classSupportedTags = {
                "p", "h1", "h2", "h3", "h4", "h5", "h6",
                "blockquote", "pre", "ul", "ol", "li", "span", "div"
        };
        for (String tag : classSupportedTags) {
            safelist.addAttributes(tag, "class");
        }
        return safelist;
    }

    public static String sanitize(String rawHtml) {
        if (rawHtml == null || rawHtml.isBlank()) {
            return "";
        }

        Document.OutputSettings outputSettings = new Document.OutputSettings().prettyPrint(false);
        String cleaned = Jsoup.clean(rawHtml, BASE_URI, QUILL_SAFELIST, outputSettings);

        Document fragment = Jsoup.parseBodyFragment(cleaned, BASE_URI);
        fragment.outputSettings(outputSettings);

        for (Element element : fragment.body().getAllElements()) {
            filterElementClasses(element);
            hardenExternalLinks(element);
        }
        return fragment.body().html();
    }

    public static boolean hasVisibleContent(String sanitizedHtml) {
        if (sanitizedHtml == null || sanitizedHtml.isBlank()) {
            return false;
        }
        Document doc = Jsoup.parseBodyFragment(sanitizedHtml, BASE_URI);
        String visibleText = doc.text().replace('\u00A0', ' ').trim();
        return !visibleText.isEmpty() || !doc.select("img").isEmpty();
    }

    private static void filterElementClasses(Element element) {
        if (!element.hasAttr("class")) {
            return;
        }
        String safeClasses = Arrays.stream(element.attr("class").split("\\s+"))
                .map(String::trim)
                .filter(token -> SAFE_QUILL_CLASS.matcher(token).matches())
                .collect(Collectors.joining(" "));

        if (safeClasses.isEmpty()) {
            element.removeAttr("class");
        } else {
            element.attr("class", safeClasses);
        }
    }

    private static void hardenExternalLinks(Element element) {
        if (!"a".equalsIgnoreCase(element.tagName())) {
            return;
        }
        if ("_blank".equalsIgnoreCase(element.attr("target"))) {
            element.attr("rel", "noopener noreferrer");
        }
    }
}
