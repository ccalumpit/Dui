/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Utilities.Loaders;

import java.util.*;
import javax.swing.*;

/**
 *
 * @author pc1
 */
public class ImageLoader {
    private static ImageLoader instance;
    private List<ImageIcon> images = new ArrayList<>();
    
    private static final String base_path = FilePathLoader.getInstance().getResourcePath();
    private static final String logo_path = FilePathLoader.getInstance().getLogoPath();
    private static final String icons_path = FilePathLoader.getInstance().getIconsPath();
    private static final String darkicons_path = FilePathLoader.getInstance().getDarkIconsPath();
    
    private ImageLoader(){
        imageManager();
    }
    
    public static ImageLoader getInstance() {
        if (instance == null) {
            instance = new ImageLoader();
        }
        return instance;
    }
    
    private void imageManager(){
        images.add(new ImageIcon(logo_path + "nihaoTrans.png"));//0
        images.add(new ImageIcon(logo_path + "nihao.png"));//1
        images.add(new ImageIcon(logo_path + "duiTrans.png"));//2
        images.add(new ImageIcon(logo_path + "dui.png"));//3
        images.add(new ImageIcon(base_path + "tere.jpg"));//4
        
        images.add(new ImageIcon(icons_path + "Home.png"));//5
        images.add(new ImageIcon(icons_path + "CompTask.png"));//6
        images.add(new ImageIcon(icons_path + "ViewFolder.png"));//7
        images.add(new ImageIcon(icons_path + "MissedTask.png"));//8
        images.add(new ImageIcon(icons_path + "Calendar.png"));//9
        images.add(new ImageIcon(icons_path + "TodaysTask.png"));//10
        images.add(new ImageIcon(icons_path + "Settings.png"));//11
        images.add(new ImageIcon(icons_path + "Logout.png"));//12
        
        images.add(new ImageIcon(icons_path + "NewTask.png"));//13
        images.add(new ImageIcon(icons_path + "CreateFolder.png"));//14
        images.add(new ImageIcon(icons_path + "MyTasks.png"));//15
        
        images.add(new ImageIcon(icons_path + "Notif.png"));//16
        images.add(new ImageIcon(icons_path + "front.png"));//17
        
        images.add(new ImageIcon(icons_path + "Min.png"));//18
        images.add(new ImageIcon(icons_path + "Exit.png"));//19
        
        //----------DARK MODE ICONS----------
        images.add(new ImageIcon(darkicons_path + "HomeDark.png"));//20
        images.add(new ImageIcon(darkicons_path + "CompTaskDark.png"));//21
        images.add(new ImageIcon(darkicons_path + "ViewFolderDark.png"));//22
        images.add(new ImageIcon(darkicons_path + "MissedTaskDark.png"));//23
        images.add(new ImageIcon(darkicons_path + "CalendarDark.png"));//24
        images.add(new ImageIcon(darkicons_path + "TodayStarDark.png"));//25
        images.add(new ImageIcon(darkicons_path + "SettingsDark.png"));//26
        images.add(new ImageIcon(darkicons_path + "LogoutDark.png"));//27
        
        images.add(new ImageIcon(darkicons_path + "NewTaskDark.png"));//28
        images.add(new ImageIcon(darkicons_path + "CreateFolderDark.png"));//29
        images.add(new ImageIcon(darkicons_path + "MyTasksDark.png"));//30
        images.add(new ImageIcon(darkicons_path + "Tonight.png"));//31
        
        images.add(new ImageIcon(darkicons_path + "NotifDark.png"));//31
    }
    
    public ImageIcon getImage(int index){
        if(index >= 0 && index < images.size()){
            return images.get(index);
        }
        return null;
    }
    
}
