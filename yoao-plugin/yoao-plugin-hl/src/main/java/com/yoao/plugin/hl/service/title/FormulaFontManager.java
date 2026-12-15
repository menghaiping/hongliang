package com.yoao.plugin.hl.service.title;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.common.usermodel.fonts.FontCharset;
import org.apache.poi.common.usermodel.fonts.FontFacet;
import org.apache.poi.common.usermodel.fonts.FontFamily;
import org.apache.poi.common.usermodel.fonts.FontInfo;
import org.apache.poi.common.usermodel.fonts.FontPitch;
import org.apache.poi.sl.draw.DrawFontManagerDefault;
import org.apache.poi.util.StringUtil;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;

/**
 * 公式字体管理器。
 *
 * <p>借鉴海报模块的资源字体方案：字体文件放项目 resources，不依赖操作系统字体。
 * WMF/EMF 里的字体名通过这里映射到项目打包的字体。</p>
 */
@Slf4j
public class FormulaFontManager extends DrawFontManagerDefault {

    private static final FormulaFontManager INSTANCE = new FormulaFontManager();

    private static final ThreadLocal<Boolean> BRACKET_RUN_OVERRIDE = new ThreadLocal<>();

    private static final String TEXT_REGULAR_RESOURCE = "font/STIXTwoText-Regular.ttf";
    private static final String TEXT_ITALIC_RESOURCE = "font/STIXTwoText-Italic.ttf";
    private static final String TEXT_BOLD_RESOURCE = "font/STIXTwoText-Bold.ttf";
    private static final String TEXT_BOLD_ITALIC_RESOURCE = "font/STIXTwoText-BoldItalic.ttf";
    private static final String MATH_REGULAR_RESOURCE = "font/STIXTwoMath-Regular.ttf";
    private static final String CJK_FONT_RESOURCE = "font/NotoSansSC-VF.ttf";
    private static final String BRACKET_FONT_RESOURCE = "font/NotoSansSC-VF.ttf";
    private static final String SYMBOL_FONT_RESOURCE = "font/Symbol.ttf";
    private static final String WINGDINGS_FONT_RESOURCE = "font/Wingdings.ttf";
    private static final String WEBDINGS_FONT_RESOURCE = "font/Webdings.ttf";
    private static final String MT_EXTRA_FONT_RESOURCE = "font/MTEXTRA.TTF";

    private static final String DEFAULT_TEXT_FAMILY = "STIX Two Text";
    private static final String DEFAULT_MATH_FAMILY = "STIX Two Math";
    private static final String DEFAULT_CJK_FAMILY = "Noto Sans SC";
    private static final String DEFAULT_BRACKET_FAMILY = "Noto Sans SC";

    private final Font textRegularFont;
    private final Font textItalicFont;
    private final Font textBoldFont;
    private final Font textBoldItalicFont;
    private final Font mathFont;
    private final Font cjkFont;
    private final Font bracketFont;
    private final Font symbolFont;
    private final Font wingdingsFont;
    private final Font webdingsFont;
    private final Font mtExtraFont;

    private final String textFamily;
    private final String mathFamily;
    private final String cjkFamily;
    private final String bracketFamily;
    private final String symbolFamily;
    private final String wingdingsFamily;
    private final String webdingsFamily;
    private final String mtExtraFamily;

    private FormulaFontManager() {
        this.textRegularFont = loadAndRegisterFont(TEXT_REGULAR_RESOURCE);
        this.textItalicFont = loadAndRegisterFont(TEXT_ITALIC_RESOURCE);
        this.textBoldFont = loadAndRegisterFont(TEXT_BOLD_RESOURCE);
        this.textBoldItalicFont = loadAndRegisterFont(TEXT_BOLD_ITALIC_RESOURCE);
        this.mathFont = loadAndRegisterFont(MATH_REGULAR_RESOURCE);
        this.cjkFont = loadAndRegisterFont(CJK_FONT_RESOURCE);
        this.bracketFont = loadAndRegisterFont(BRACKET_FONT_RESOURCE);
        this.symbolFont = loadAndRegisterFont(SYMBOL_FONT_RESOURCE);
        this.wingdingsFont = loadAndRegisterFont(WINGDINGS_FONT_RESOURCE);
        this.webdingsFont = loadAndRegisterFont(WEBDINGS_FONT_RESOURCE);
        this.mtExtraFont = loadAndRegisterFont(MT_EXTRA_FONT_RESOURCE);

        this.textFamily = familyOf(textRegularFont, DEFAULT_TEXT_FAMILY);
        this.mathFamily = familyOf(mathFont, DEFAULT_MATH_FAMILY);
        this.cjkFamily = familyOf(cjkFont, DEFAULT_CJK_FAMILY);
        this.bracketFamily = familyOf(bracketFont, DEFAULT_BRACKET_FAMILY);
        this.symbolFamily = familyOf(symbolFont, "Symbol");
        this.wingdingsFamily = familyOf(wingdingsFont, "Wingdings");
        this.webdingsFamily = familyOf(webdingsFont, "Webdings");
        this.mtExtraFamily = familyOf(mtExtraFont, "MT Extra");
    }

    public static FormulaFontManager getInstance() {
        return INSTANCE;
    }

    public static void setBracketRunOverride() {
        BRACKET_RUN_OVERRIDE.set(Boolean.TRUE);
    }

    public static void clearBracketRunOverride() {
        BRACKET_RUN_OVERRIDE.remove();
    }

    public static String getBracketFamily() {
        return INSTANCE.bracketFamily;
    }

    public static boolean isBracketOnly(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        return text.codePoints().allMatch(cp -> cp == '(' || cp == ')' || cp == '[' || cp == ']'
                || cp == '{' || cp == '}');
    }

    public static boolean isSymbolFontInfo(FontInfo fontInfo) {
        if (fontInfo == null) {
            return false;
        }
        return fontInfo.getCharset() == FontCharset.SYMBOL || isSymbolFontName(fontInfo.getTypeface());
    }

    @Override
    public FontInfo getMappedFont(Graphics2D graphics, FontInfo fontInfo) {
        ensureRegistered();
        if (Boolean.TRUE.equals(BRACKET_RUN_OVERRIDE.get())) {
            return new MappedFontInfo(fontInfo, bracketFamily, FontCharset.ANSI);
        }
        if (isSymbolFontInfo(fontInfo)) {
            return new MappedFontInfo(fontInfo, symbolFamilyFor(fontInfo));
        }
        return new MappedFontInfo(fontInfo, normalFamilyFor(fontInfo));
    }

    @Override
    public FontInfo getFallbackFont(Graphics2D graphics, FontInfo fontInfo) {
        ensureRegistered();
        if (Boolean.TRUE.equals(BRACKET_RUN_OVERRIDE.get())) {
            return new MappedFontInfo(fontInfo, bracketFamily, FontCharset.ANSI);
        }
        if (isSymbolFontInfo(fontInfo)) {
            return new MappedFontInfo(fontInfo, symbolFamilyFor(fontInfo));
        }
        return new MappedFontInfo(fontInfo, normalFamilyFor(fontInfo));
    }

    /**
     * POI 4.1.2 的 HWMF 绘制路径不调用本方法，这里保留给其他 POI 绘制路径使用。
     */
    @Override
    public String mapFontCharset(Graphics2D graphics, FontInfo fontInfo, String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        if (isSymbolFontInfo(fontInfo)) {
            return super.mapFontCharset(graphics, fontInfo, text);
        }
        if (containsPrivateUse(text)) {
            return StringUtil.mapMsCodepointString(text);
        }
        return super.mapFontCharset(graphics, fontInfo, text);
    }

    @Override
    public Font createAWTFont(Graphics2D graphics, FontInfo fontInfo, double size, boolean bold, boolean italic) {
        ensureRegistered();
        String family;
        if (Boolean.TRUE.equals(BRACKET_RUN_OVERRIDE.get())) {
            family = bracketFamily;
        } else {
            family = isSymbolFontInfo(fontInfo) ? symbolFamilyFor(fontInfo) : normalFamilyFor(fontInfo);
        }
        Font sourceFont = fontForFamily(family, bold, italic);
        if (sourceFont != null && size > 0) {
            return sourceFont.deriveFont((float) size);
        }
        return super.createAWTFont(graphics, fontInfo, size, bold, italic);
    }

    private static boolean isSymbolFontName(String typeface) {
        if (!hasText(typeface)) {
            return false;
        }
        String name = typeface.toLowerCase(Locale.ROOT).trim();
        return name.contains("wingdings")
                || name.contains("webdings")
                || name.contains("mt extra")
                || name.contains("mtextra")
                || name.contains("symbol");
    }

    private String normalFamilyFor(FontInfo fontInfo) {
        if (fontInfo == null) {
            return textFamily;
        }
        if (fontInfo.getCharset() == FontCharset.GB2312 || isCjkFontName(fontInfo.getTypeface())) {
            return cjkFamily;
        }
        if (isMathFontName(fontInfo.getTypeface())) {
            return mathFamily;
        }
        return textFamily;
    }

    private boolean isCjkFontName(String typeface) {
        if (!hasText(typeface)) {
            return false;
        }
        String name = typeface.toLowerCase(Locale.ROOT).trim();
        return name.contains("simsun")
                || name.contains("song")
                || name.contains("kai")
                || name.contains("hei")
                || name.contains("yahei")
                || name.contains("noto")
                || name.contains("system");
    }

    private boolean isMathFontName(String typeface) {
        if (!hasText(typeface)) {
            return false;
        }
        String name = typeface.toLowerCase(Locale.ROOT).trim();
        return name.contains("math")
                || name.contains("stix")
                || name.contains("cambria");
    }

    private String symbolFamilyFor(FontInfo fontInfo) {
        String typeface = fontInfo == null ? null : fontInfo.getTypeface();
        if (!hasText(typeface)) {
            return symbolFamily;
        }
        String name = typeface.toLowerCase(Locale.ROOT).trim();
        if (name.contains("wingdings")) {
            return wingdingsFamily;
        }
        if (name.contains("webdings")) {
            return webdingsFamily;
        }
        if (name.contains("mt extra") || name.contains("mtextra")) {
            return mtExtraFamily;
        }
        return symbolFamily;
    }

    private Font fontForFamily(String family, boolean bold, boolean italic) {
        if (bracketFamily.equals(family)) {
            return bracketFont;
        }
        if (textFamily.equals(family)) {
            if (bold && italic) {
                return textBoldItalicFont;
            }
            if (bold) {
                return textBoldFont;
            }
            if (italic) {
                return textItalicFont;
            }
            return textRegularFont;
        }
        if (mathFamily.equals(family)) {
            return mathFont;
        }
        if (cjkFamily.equals(family)) {
            return cjkFont;
        }
        if (symbolFamily.equals(family)) {
            return symbolFont;
        }
        if (wingdingsFamily.equals(family)) {
            return wingdingsFont;
        }
        if (webdingsFamily.equals(family)) {
            return webdingsFont;
        }
        if (mtExtraFamily.equals(family)) {
            return mtExtraFont;
        }
        return textRegularFont;
    }

    private Font loadAndRegisterFont(String resource) {
        InputStream inputStream = FormulaFontManager.class.getClassLoader().getResourceAsStream(resource);
        if (inputStream == null) {
            log.warn("formula font resource not found: {}", resource);
            return null;
        }
        try (InputStream stream = inputStream) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, stream);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (Exception e) {
            log.warn("load formula font failed: {}", resource, e);
            return null;
        }
    }

    private void ensureRegistered() {
        GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames(Locale.ROOT);
    }

    private boolean containsPrivateUse(String text) {
        return text.codePoints().anyMatch(cp -> cp >= 0xF000 && cp <= 0xF0FF);
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String familyOf(Font font, String defaultFamily) {
        return font == null ? defaultFamily : font.getFamily();
    }

    /**
     * 保留原字体记录里的字符集、粗细等信息，只替换 typeface。
     */
    private static class MappedFontInfo implements FontInfo {
        private final FontInfo delegate;
        private final String typeface;
        private final FontCharset charsetOverride;

        private MappedFontInfo(FontInfo delegate, String typeface) {
            this(delegate, typeface, null);
        }

        private MappedFontInfo(FontInfo delegate, String typeface, FontCharset charsetOverride) {
            this.delegate = delegate;
            this.typeface = typeface;
            this.charsetOverride = charsetOverride;
        }

        @Override
        public Integer getIndex() {
            return delegate == null ? null : delegate.getIndex();
        }

        @Override
        public void setIndex(int index) {
            if (delegate != null) {
                delegate.setIndex(index);
            }
        }

        @Override
        public String getTypeface() {
            return typeface;
        }

        @Override
        public void setTypeface(String typeface) {
            // 固定使用资源字体，忽略 WMF/EMF 原始字体名
        }

        @Override
        public FontCharset getCharset() {
            if (charsetOverride != null) {
                return charsetOverride;
            }
            return delegate == null ? null : delegate.getCharset();
        }

        @Override
        public void setCharset(FontCharset charset) {
            if (delegate != null) {
                delegate.setCharset(charset);
            }
        }

        @Override
        public FontFamily getFamily() {
            return delegate == null ? null : delegate.getFamily();
        }

        @Override
        public void setFamily(FontFamily family) {
            if (delegate != null) {
                delegate.setFamily(family);
            }
        }

        @Override
        public FontPitch getPitch() {
            return delegate == null ? null : delegate.getPitch();
        }

        @Override
        public void setPitch(FontPitch pitch) {
            if (delegate != null) {
                delegate.setPitch(pitch);
            }
        }

        @Override
        public byte[] getPanose() {
            return delegate == null ? null : delegate.getPanose();
        }

        @Override
        public void setPanose(byte[] panose) {
            if (delegate != null) {
                delegate.setPanose(panose);
            }
        }

        @Override
        public List<? extends FontFacet> getFacets() {
            return delegate == null ? null : delegate.getFacets();
        }
    }
}
