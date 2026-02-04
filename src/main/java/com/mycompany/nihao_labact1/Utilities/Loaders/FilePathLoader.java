/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Utilities.Loaders;

/**
 *
 * @author tcanazares
 */
public class FilePathLoader {
    private static final FilePathLoader instance = new FilePathLoader();

    private static final String BASE_PATH = "src\\main\\java\\com\\mycompany\\nihao_resource\\";
    private static final String LOGO_PATH = BASE_PATH + "logos\\";
    private static final String ICONS_PATH = BASE_PATH + "icons\\";
    private static final String DARK_ICONS_PATH = BASE_PATH + "darkIcons\\"; 

    private FilePathLoader() {
    }

    public static FilePathLoader getInstance() {
        return instance;
    }

    public String getLogoPath() {
        return LOGO_PATH;
    }

    public String getIconsPath() {
        return ICONS_PATH;
    }

    public String getDarkIconsPath() {
        return DARK_ICONS_PATH;
    }

    public String getResourcePath() {
        return BASE_PATH;
    }
}
