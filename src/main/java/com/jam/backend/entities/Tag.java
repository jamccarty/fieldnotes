package com.jam.backend.Entities;

import java.util.ArrayList;

public class Tag extends DatabaseObject {
    private static final int BASE_MENU_LEVEL = 0;
    private static final int DEFAULT_LEVEL = 1;

    private boolean is_category;
    private Integer menu_level;

    // in TagCategories
    private ArrayList<Tag> parent_categories;
    private ArrayList<Tag> child_tags;

    Tag (String text) {
        super(text);
        this.is_category = false;
        this.menu_level = DEFAULT_LEVEL;
        this.parent_categories = new ArrayList<>();
        this.child_tags = new ArrayList<>();
    }

    @Override
    public String toString() {
        return "Note -\n\tid: " + this.id +
                        "\n\tname: " + this.text +
                        "\n\tcategory status: " + this.is_category +
                        "\n\tmenu level: " + this.menu_level +
                        "\n\tNumber parent categories: " + this.parent_categories.size() +
                        "\n\tNumber child tags: " + this.child_tags.size();
    }

    public void setCategoryStatus(boolean is_category) {
        this.is_category = is_category;
    }

    public boolean getCategoryStatus() {
        return this.is_category;
    }

    public ArrayList<Tag> getParentCategories() {
        return this.parent_categories;
    }

    public void setParentCategories(ArrayList<Tag> parent_categories) {
        this.parent_categories = parent_categories;
    }

    public void addParentCategory(Tag parent_category) {
        if (this.parent_categories == null) {
            this.parent_categories = new ArrayList<>();
        }
        this.parent_categories.add(parent_category);
    }

    public void addMultipleParentCategories(ArrayList<Tag> parent_categories) {
        if (this.parent_categories == null) {
            this.parent_categories = new ArrayList<>();
        }
        this.parent_categories.addAll(parent_categories);
    }

    public ArrayList<Tag> getChildTags() {
        return this.child_tags;
    }

    public void setChildTags(ArrayList<Tag> child_tags) {
        this.child_tags = child_tags;
    }

    public void addChildTag(Tag child_tag) {
        if (this.child_tags == null) {
            this.child_tags = new ArrayList<>();
        }
        this.child_tags.add(child_tag);
    }

    public void addMultipleChildTags(ArrayList<Tag> child_tags) {
        if (this.child_tags == null) {
            this.child_tags = new ArrayList<>();
        }
        this.child_tags.addAll(child_tags);
    }

    public Integer getMenuLevel() {
        return this.menu_level;
    }

    public void setMenuLevel(int menu_level) {
        this.menu_level = menu_level;
    }
}
