package com.mootcourtclub.web.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.safety.Safelist;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
        String normalizedQuillHtml = normalizeQuillRawHtml(rawHtml, outputSettings);
        String cleaned = Jsoup.clean(normalizedQuillHtml, BASE_URI, QUILL_SAFELIST, outputSettings);

        Document fragment = Jsoup.parseBodyFragment(cleaned, BASE_URI);
        fragment.outputSettings(outputSettings);

        for (Element element : fragment.body().getAllElements()) {
            filterElementClasses(element);
            hardenExternalLinks(element);
            normalizeNonBreakingSpaces(element);
        }
        return fragment.body().html();
    }

    /**
     * Chuyen doi danh sach cham Quill 2 (<ol><li data-list="bullet">) thanh <ul><li> chuan HTML
     * va loai bo <span class="ql-ui"> rong truoc khi loc qua Safelist chong XSS.
     */
    private static String normalizeQuillRawHtml(String rawHtml, Document.OutputSettings outputSettings) {
        Document rawDoc = Jsoup.parseBodyFragment(rawHtml, BASE_URI);
        rawDoc.outputSettings(outputSettings);

        for (Element uiSpan : rawDoc.select("span.ql-ui")) {
            if (uiSpan.text().isEmpty() && uiSpan.childrenSize() == 0) {
                uiSpan.remove();
            }
        }

        List<Element> orderedLists = new ArrayList<>(rawDoc.select("ol"));
        for (Element ol : orderedLists) {
            normalizeQuillOrderedList(ol);
        }
        return rawDoc.body().html();
    }

    private static void normalizeQuillOrderedList(Element ol) {
        List<Element> listItems = new ArrayList<>();
        for (Element child : ol.children()) {
            if ("li".equalsIgnoreCase(child.tagName())) {
                listItems.add(child);
            }
        }
        if (listItems.isEmpty()) {
            return;
        }
        boolean hasQuillDataList = listItems.stream().anyMatch(li -> li.hasAttr("data-list"));
        if (!hasQuillDataList) {
            return;
        }

        List<Element> replacementLists = new ArrayList<>();
        String currentTag = null;
        Element currentGroup = null;

        for (Element li : listItems) {
            String listType = li.attr("data-list").trim();
            String targetTag = "bullet".equalsIgnoreCase(listType) ? "ul" : "ol";
            li.removeAttr("data-list");

            if (!targetTag.equals(currentTag) || currentGroup == null) {
                currentGroup = new Element(targetTag);
                if (ol.hasAttr("class")) {
                    currentGroup.attr("class", ol.attr("class"));
                }
                replacementLists.add(currentGroup);
                currentTag = targetTag;
            }
            li.remove();
            currentGroup.appendChild(li);
        }

        for (Element group : replacementLists) {
            ol.before(group);
        }
        ol.remove();
    }

    private static void normalizeNonBreakingSpaces(Element element) {
        for (Node child : element.childNodes()) {
            if (child instanceof TextNode textNode) {
                String text = textNode.getWholeText();
                if (text.indexOf('\u00A0') >= 0) {
                    textNode.text(text.replace('\u00A0', ' '));
                }
            }
        }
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
