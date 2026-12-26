package com.tachibana.downloader.ui.filemanager;

import com.tachibana.downloader.ui.filemanager.FileNode;

/* loaded from: classes3.dex */
public class FileManagerNode implements FileNode<FileManagerNode> {
    public static final String PARENT_DIR = "..";
    public static final String ROOT_DIR = "/";
    private boolean enabled;
    private String node;
    private int nodeType;

    public FileManagerNode(String item, int itemType, boolean enabled) {
        this.node = item;
        this.nodeType = itemType;
        this.enabled = enabled;
    }

    @Override // com.tachibana.downloader.ui.filemanager.FileNode
    public String getName() {
        return this.node;
    }

    @Override // com.tachibana.downloader.ui.filemanager.FileNode
    public void setName(String name) {
        this.node = name;
    }

    @Override // com.tachibana.downloader.ui.filemanager.FileNode
    public int getType() {
        return this.nodeType;
    }

    @Override // com.tachibana.downloader.ui.filemanager.FileNode
    public void setType(int type) {
        this.nodeType = type;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isDirectory() {
        return this.nodeType == FileNode.Type.DIR;
    }

    @Override // com.tachibana.downloader.ui.filemanager.FileNode, java.lang.Comparable
    public int compareTo(FileManagerNode another) {
        return this.node.compareTo(another.getName());
    }

    public boolean equals(Object o) {
        if (!(o instanceof FileManagerNode)) {
            return false;
        }
        if (o == this) {
            return true;
        }
        FileManagerNode fileManagerNode = (FileManagerNode) o;
        String str = this.node;
        return (str == null || str.equals(fileManagerNode.node)) && this.nodeType == fileManagerNode.nodeType && this.enabled == fileManagerNode.enabled;
    }

    public String toString() {
        return "FileManagerNode{node='" + this.node + "', nodeType=" + this.nodeType + ", enabled=" + this.enabled + '}';
    }
}
