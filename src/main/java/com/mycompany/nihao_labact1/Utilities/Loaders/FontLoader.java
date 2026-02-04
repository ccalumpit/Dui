/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Utilities.Loaders;
import java.awt.*;
import java.io.*;
/**
 *
 * @author debij
 */
public class FontLoader {
    
    private static FontLoader instance;
    private Font customFont;

    private FontLoader() {
        try {  
            customFont = Font.createFont(Font.TRUETYPE_FONT, new File(
                    FilePathLoader.getInstance().getResourcePath() + "\\Baloo2Font.ttf"));
            customFont = customFont.deriveFont(18f);
        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
            // fallback
            customFont = new Font("Quicksand", Font.PLAIN, 18);
        }
        
    }

    public static FontLoader getInstance() {
        if (instance == null) {
            instance = new FontLoader();
        }
        return instance;
    }

    public Font getFont(float size) {
        return customFont.deriveFont(size);
    }
    
    public Font getQuicksandFont(int style, float size) {
        return new Font("Quicksand", style, (int) size);
    }
}
