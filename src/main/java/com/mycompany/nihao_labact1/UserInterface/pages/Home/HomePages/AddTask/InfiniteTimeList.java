/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.AddTask;

import java.util.Arrays;
import java.util.List;
import javax.swing.AbstractListModel;
import javax.swing.JList;

/**
 *
 * @author User
 */
public class InfiniteTimeList extends AbstractListModel<String> {
    private final List<String> originalData;

    public InfiniteTimeList(String[] data) {
        this.originalData = Arrays.asList(data);
    }

    @Override
    public int getSize() {
        return 1000;
    }

    @Override
    public String getElementAt(int index) {
        if (originalData.isEmpty()) {
            return "";
        }
        int dataIndex = index % originalData.size();
        return originalData.get(dataIndex);
    }

    public String getCenterValue(JList<?> list, int centerIndex) {
        int firstVisible = list.getFirstVisibleIndex();
        if (firstVisible == -1) {
            return "";
        }
        int centerModelIndex = firstVisible + (list.getLastVisibleIndex() - firstVisible) / 2;
        return getElementAt(centerModelIndex);
    }


    public int getInitialScrollIndex(String value, int centerIndex) {
        int originalIndex = originalData.indexOf(value);
        if (originalIndex == -1) {
            return getSize() / 2; 
        }
        int largeOffset = originalData.size() * 50;

        return largeOffset + originalIndex - centerIndex;
    }
}
