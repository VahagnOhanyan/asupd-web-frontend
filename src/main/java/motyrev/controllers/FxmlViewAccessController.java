/*
 * Copyright (c) 2008-2022
 * LANIT
 * All rights reserved.
 *
 * This product and related documentation are protected by copyright and
 * distributed under licenses restricting its use, copying, distribution, and
 * decompilation. No part of this product or related documentation may be
 * reproduced in any form by any means without prior written authorization of
 * LANIT and its licensors, if any.
 *
 * $
 */
package motyrev.controllers;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import org.springframework.stereotype.Component;

import java.util.HashSet;

/**
 * todo Document type FxmlViewAccessController
 */
@Component
public class FxmlViewAccessController {

    public static void resolveAccess(Node node, HashSet checked, boolean hasAccess) {
        //System.out.println("resolveAccess");
        if (null == checked) {
            checked = new HashSet<Node>();
            checked.add(node);
        } else if (checked.contains(node))
            return;


        checked.add(node);
        if (node instanceof MenuBar) {
            MenuBar menuBar = (MenuBar) node;
            for (Menu menu : menuBar.getMenus()) {
                checked.add(menu);
                for (MenuItem menuItem : menu.getItems()) {
                    checked.add(menuItem);
                    if (menuItem.getId() != null) {
                        for (String key : ContextController.authorities.keySet()) {
                            if (key.contains(menuItem.getId())) {
                                int accessType = ContextController.authorities.get(key);
                                if (accessType == 4 || !hasAccess) {
                                    menuItem.setVisible(false);
                                    break;
                                }
                                if (accessType == 1) {
                                    menuItem.setVisible(true);
                                    break;
                                }

                            }
                        }
                    }
                }
            }
        }


        if (node instanceof ToolBar) {
            ToolBar toolBar = (ToolBar) node;
            for (Node n : toolBar.getItems()) {
                if (n instanceof Parent) {
                    boolean hasPrivilege = false;
                    if (n.getId() != null) {
                        for (String key : ContextController.authorities.keySet()) {
                            if (key.contains(n.getId())) {
                                hasPrivilege = true;
                                int accessType = ContextController.authorities.get(key);
                                if (accessType == 4 || !hasAccess) {
                                    n.setVisible(false);
                                    checked.add(n);
                                    break;
                                }
                                if (accessType == 1) {
                                    n.setVisible(true);
                                    Parent parent = (Parent) n;
                                    resolveAccess(parent, checked, hasAccess);
                                    break;
                                }


                            }
                            if (!hasPrivilege) {
                                Parent parent = (Parent) n;
                                resolveAccess(parent, checked, hasAccess);
                            }
                        }
                    } else {
                        Parent parent = (Parent) n;
                        resolveAccess(parent, checked, hasAccess);
                    }
                }
            }
        }

        if (node instanceof Button) {
            //System.out.println("Button");
            if (node.getId() != null) {
                //System.out.println("node.getId(): " + node.getId());
                for (String key : ContextController.authorities.keySet()) {
                    System.out.println(key);
                    if (key.contains(node.getId())) {
                        int accessType = ContextController.authorities.get(key);
                        System.out.println(accessType);
                        if (accessType == 1 || !hasAccess) {
                            node.setDisable(false);
                            break;
                        }
                        if (accessType == 4) {
                            node.setDisable(true);
                            break;
                        }

                    }
                }
            }
        }


        if (node instanceof MenuButton) {
            MenuButton menuButton = (MenuButton) node;
            for (MenuItem menuItem : menuButton.getItems()) {
                checked.add(menuItem);
                if (menuItem.getId() != null) {
                    for (String key : ContextController.authorities.keySet()) {
                        if (key.contains(menuItem.getId())) {
                            int accessType = ContextController.authorities.get(key);
                            if (accessType == 4 || !hasAccess) {
                                menuItem.setVisible(false);
                                break;
                            }
                            if (accessType == 1) {
                                menuItem.setVisible(true);
                                break;
                            }

                        }
                    }
                }
            }
            disableEmptyMenuButton(menuButton);
        }


        if (node instanceof SplitPane) {
            SplitPane splitPane = (SplitPane) node;
            for (Node n : splitPane.getItems()) {
                if (n instanceof Parent) {
                    if (n.getId() != null) {
                        boolean hasPrivilege = false;
                        for (String key : ContextController.authorities.keySet()) {
                            if (key.contains(n.getId())) {
                                hasPrivilege = true;
                                int accessType = ContextController.authorities.get(key);
                                if (accessType == 4 || !hasAccess) {
                                    n.setVisible(false);
                                    checked.add(n);
                                    break;
                                }
                                if (accessType == 1) {
                                    n.setVisible(true);
                                    Parent parent = (Parent) n;
                                    resolveAccess(parent, checked, hasAccess);
                                    break;
                                }

                            }

                        }
                        if (!hasPrivilege) {
                            Parent parent = (Parent) n;
                            resolveAccess(parent, checked, hasAccess);
                        }
                    } else {
                        Parent parent = (Parent) n;
                        resolveAccess(parent, checked, hasAccess);
                    }
                }
            }
        }


        if (node instanceof TreeView) {
            boolean hasPrivilege = false;
            if (node.getId() != null) {
                for (String k : ContextController.authorities.keySet()) {
                    if (k.contains(node.getId())) {
                        hasPrivilege = true;
                        int accessType = ContextController.authorities.get(k);
                        if (!hasAccess) {
                            node.setDisable(true);
                            break;
                        }
                        if (accessType == 4) {
                            node.setVisible(false);
                            break;
                        }
                        if (accessType == 1) {
                            node.setVisible(true);
                            TreeView<String> treeView = (TreeView) node;
                            TreeItem<String> treeItem = treeView.getTreeItem(0);
                            resolveAccess(treeItem, hasAccess);
                            deleteLeafItems(treeItem);
                            break;
                        }
                    }
                    if (!hasPrivilege) {
                        TreeView<String> treeView = (TreeView) node;
                        TreeItem<String> treeItem = treeView.getTreeItem(0);
                        resolveAccess(treeItem, hasAccess);
                        deleteLeafItems(treeItem);
                    }
                }
            } else {
                TreeView<String> treeView = (TreeView) node;
                TreeItem<String> treeItem = treeView.getTreeItem(0);
                resolveAccess(treeItem, hasAccess);
                deleteLeafItems(treeItem);
            }
        }


        if (node instanceof Parent) {
            Parent parent = (Parent) node;
            for (Node n : parent.getChildrenUnmodifiable()) {
                if (n instanceof Parent) {
                    Parent parent1 = (Parent) n;
                    resolveAccess(parent1, checked, hasAccess);
                }
            }
        }

    }

    private static void disableEmptyMenuButton(Node node) {
        if (node instanceof MenuButton) {
            System.out.println("node: " + node.getId());
            for (MenuItem item :
                    ((MenuButton) node).getItems()) {
                if (item.isVisible() && item.getId() != null && !item.getId().equals("")) {
                    System.out.println("visible " + item.getId());
                    node.setDisable(false);
                    break;
                }
                node.setDisable(true);
            }


        }
    }

    private static void deleteLeafItems(TreeItem<String> treeItem) {
        for (int i = 0; i < treeItem.getChildren().size(); i++) {
            if (treeItem.getChildren().get(i).isLeaf()) {
                if (!treeItem.getChildren().get(i).getValue().equals("Табель")) {
                    treeItem.getChildren().remove(treeItem.getChildren().get(i));
                    --i;
                }

            }
        }

    }

    public static void resolveAccess(TreeItem<String> rootItem, boolean hasAccess) {
        for (int i = 0; i < rootItem.getChildren().size(); i++) {
            String value = rootItem.getChildren().get(i).getValue();
            TreeItem<String> child = rootItem.getChildren().get(i);
            for (String key : ContextController.authorities.keySet()) {
                if (key.contains(getTranslatedValue(value)) && key.startsWith("read")) {
                    int accessType = ContextController.authorities.get(key);
                    if (accessType == 4 || !hasAccess) {
                        rootItem.getChildren().remove(rootItem.getChildren().get(i));
                        --i;
                        break;
                    }
                }
            }
            if (!child.getChildren().isEmpty()) {
                resolveAccess(child, hasAccess);
            }


        }
    }

    public static CharSequence getTranslatedValue(String value) {
        String v = value;
        switch (value) {
            case "Менеджмент":
                v = "Management";
                break;
            case "Мои задачи":
            case "Задача":
            case "В работе":
            case "Выполнено":
            case "Проверено":
            case "Утверждено":
            case "В ожидании":
                v = "Task";
                break;
            case "Справочники":
                v = "Reference";
                break;
            case "Контракты":
                v = "Contract";
                break;
            case "Заявки":
                v = "Request";
                break;
            case "ТехАкт":
                v = "TechAct";
                break;
            case "ТехАкты":
                v = "TechActs";
                break;
            case "Мои проекты":
            case "Проекты (Направления)":
                v = "Project";
                break;
            case "Заказчики":
            case "Заказчик":
                v = "Customer";
                break;
            case "Площадки":
            case "Площадка (Подразделение)":
                v = "Site";
                break;
            case "Сотрудники":
                v = "Employee";
                break;
            case "Табель":
                v = "TimeSheet";
                break;
            case "Ресурсный отчёт":
                v = "Resource";
                break;
            case "Эффективность сотрудников":
                v = "Eff";
                break;
            case "АСУ ПД vs 1C":
                v = "Asupd1c";
                break;
        }
        return v;
    }
}
