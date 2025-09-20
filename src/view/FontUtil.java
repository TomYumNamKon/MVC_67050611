package view;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

public final class FontUtil {
    private FontUtil(){}

    private static Font tryLoadBundledFont(String resourcePath, float size){
        try (InputStream in = FontUtil.class.getResourceAsStream(resourcePath)) {
            if (in == null) return null;
            Font f = Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(size);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            return f;
        } catch (Exception ignore){
            return null;
        }
    }

    private static String pickAvailableFamily(String[] preferred){
        String[] avail = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        Set<String> set = new HashSet<>();
        for (String a : avail) set.add(a.toLowerCase());
        for (String want : preferred){
            if (set.contains(want.toLowerCase())) return want;
        }
        return "Dialog";
    }

    public static void applyThaiCapableUIFont(float size){
        Font bundled = tryLoadBundledFont("/fonts/NotoSansThai-Regular.ttf", size);
        Font ui;
        if (bundled != null){
            ui = bundled;
        } else {
            String family = pickAvailableFamily(new String[]{
                    "Noto Sans Thai","Sarabun","TH Sarabun New","Leelawadee UI","Leelawadee","Tahoma","Thonburi"
            });
            ui = new Font(family, Font.PLAIN, Math.round(size));
        }
        FontUIResource fuir = new FontUIResource(ui);
        java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()){
            Object key = keys.nextElement();
            Object val = UIManager.get(key);
            if (val instanceof FontUIResource){
                UIManager.put(key, fuir);
            }
        }
    }
}
