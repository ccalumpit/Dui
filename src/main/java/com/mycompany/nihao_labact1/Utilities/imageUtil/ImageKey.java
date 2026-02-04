/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Utilities.imageUtil;

import com.mycompany.nihao_labact1.Utilities.Loaders.ImageLoader;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import javax.swing.ImageIcon;

/**
 *
 * @author debij
 */
public enum ImageKey {
    NIHAOTRANS("Nihao", ImageLoader.getInstance().getImage(0), ImageLoader.getInstance().getImage(0)),
    NIHAO(null, ImageLoader.getInstance().getImage(1), ImageLoader.getInstance().getImage(1)),
    DUITRANS(null, ImageLoader.getInstance().getImage(2), ImageLoader.getInstance().getImage(2)),
    DUI(null, ImageLoader.getInstance().getImage(3), ImageLoader.getInstance().getImage(3)),
    PROFILE(null, ImageLoader.getInstance().getImage(4), ImageLoader.getInstance().getImage(4)),
    HOME("Home", ImageLoader.getInstance().getImage(5), ImageLoader.getInstance().getImage(20)),
    COMPLETED("Completed", ImageLoader.getInstance().getImage(6), ImageLoader.getInstance().getImage(21)),
    FOLDERS("Folders", ImageLoader.getInstance().getImage(7), ImageLoader.getInstance().getImage(22)),
    MISSED("Missed", ImageLoader.getInstance().getImage(8), ImageLoader.getInstance().getImage(23)),
    CALENDAR("Calendar", ImageLoader.getInstance().getImage(9), ImageLoader.getInstance().getImage(24)),
    TODAY("Today", ImageLoader.getInstance().getImage(10), ImageLoader.getInstance().getImage(25)),
    SETTINGS("Settings", ImageLoader.getInstance().getImage(11), ImageLoader.getInstance().getImage(26)),
    LOGOUT("Logout", ImageLoader.getInstance().getImage(12), ImageLoader.getInstance().getImage(27)),
    NEWTASK(null, ImageLoader.getInstance().getImage(13), ImageLoader.getInstance().getImage(28)),
    CREATEFOLDER(null, ImageLoader.getInstance().getImage(14), ImageLoader.getInstance().getImage(29)),
    MYTASKS(null, ImageLoader.getInstance().getImage(15), ImageLoader.getInstance().getImage(30)),
    NOTIF(null, ImageLoader.getInstance().getImage(16), ImageLoader.getInstance().getImage(31)),
    FRONT(null, ImageLoader.getInstance().getImage(17), null),
    MINIMIZE(null, ImageLoader.getInstance().getImage(18), null),
    EXIT(null, ImageLoader.getInstance().getImage(19), null),
    MOON(null, ImageLoader.getInstance().getImage(31), null);

    private final String key;
    private final ImageIcon icon;
    private final ImageIcon darkIcon;

        ImageKey(String key, ImageIcon icon, ImageIcon darkIcon) {
        this.key = key;
        this.icon = icon;
        this.darkIcon = darkIcon;
    }
        
    public String getKey() {
        return key;
    }
    
    public ImageIcon getIcon(){
        return icon;
    }
    
    public ImageIcon getDarkIcon(){
        return darkIcon;
    }
    
    public ImageIcon getThemedIcon() {
        return ThemeManager.getInstance().isDarkMode() ? darkIcon : icon;
    }
}
