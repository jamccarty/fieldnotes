package com.jam.backend.Service;

import java.util.ArrayList;

import com.jam.backend.DAO.TagDAO;
import com.jam.backend.Entities.Tag;

public class TagService extends CategoricalService<Tag, TagDAO>{
    public TagService() {
        super(new TagDAO());
    }

    /**
     * get descendants of tag specified by tag_id
     * @param tag_id
     * @param getAllDescendants boolean specifying whether or not to get all descendants
     *                          or just immediate children only
     * @return ArrayList<Tag>
     */
    public ArrayList<Tag> getDescendants(int tag_id, boolean getAllDescendants) {
        ArrayList<Tag> children = this.DAO.getByParentId(tag_id);
        ArrayList<Tag> descendants = new ArrayList<>();

        if (children == null) {
            return descendants;
        } else {
            descendants.addAll(children);
        }

        if (getAllDescendants) {
            for (Tag child_tag : children) {
                if (child_tag.getCategoryStatus()) {
                    ArrayList<Tag> grandchild_tags = this.DAO.getByParentId(child_tag.getId());
                    descendants.addAll(grandchild_tags);
                }
            }
        }

        return descendants;
    }
}
