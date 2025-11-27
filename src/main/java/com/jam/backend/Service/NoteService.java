package com.jam.backend.Service;

import java.util.ArrayList;

import com.jam.backend.DAO.ContinuityDAO;
import com.jam.backend.DAO.NoteDAO;
import com.jam.backend.DAO.TagDAO;
import com.jam.backend.DAO.UniverseDAO;
import com.jam.backend.Entities.Continuity;
import com.jam.backend.Entities.ContinuityFactory;
import com.jam.backend.Entities.Note;
import com.jam.backend.Entities.NoteFactory;
import com.jam.backend.Entities.Tag;
import com.jam.backend.Entities.TagFactory;
import com.jam.backend.Entities.Universe;
import com.jam.backend.Entities.UniverseFactory;
import com.jam.backend.Exceptions.BadDataException;
import com.jam.backend.Exceptions.BlankTextException;
import com.jam.backend.Exceptions.DMLException;
import com.jam.backend.Exceptions.DQLException;

public class NoteService extends DatabaseObjectService<Note, NoteDAO> {
    
    private TagService tagService;
    private UniverseService universeService;
    private ContinuityService continuityService;

    public static final int SUCCESS = 1;
    public static final int SOMETHING_WENT_WRONG = -1;
    public static final int SOMETHING_WENT_SLIGHTLY_WRONG = -2;

    public NoteService() {
        super(new NoteDAO());
    }
    

    /**
     * pushes new note to database
     * assumes universe already exists in database
     * @param note_text body text of Note
     * @param tags ArrayList<Tag> of all Tag objects used for this Note; if no Tags,
     *             should be empty ArrayList<>
     * @param universe Universe instance attached to this Note (can be null)
     * @param continuity Continuity instance attached to this Note
     * @return NotesAppService.SUCCESS on success;
     *         NotesAppService.SOMETHING_WENT_SLIGHTLY_WRONG if Note successfully inserted,
     *         but some/all Tags were not successfully inserted;
     *         NotesAppSerivce.SOMETHING_WENT_WRONG if Note was not successfully inserted
     *         due to SQL error;
     * @throws BadDataException when tags, universe, or continuity do not have valid ids, or if body_text is null
     * @throws BlankTextException if body_text is empty string or if tag/continuity/universe name variable is empty string
     */
    public int postNote(String note_text, ArrayList<Tag> tags, Universe universe, Continuity continuity) throws BadDataException, BlankTextException {
        int return_value = SUCCESS;

        if (!universe.validateData() || universe.getId() == null) {
            throw new BadDataException("universe must exist in database to create Note");
        }

        ContinuityDAO continuityDAO = new ContinuityDAO();
        int continuity_id;

        if (continuity == null) {
            continuity_id = Continuity.ALL_CONTINUITIES;
        } else {
            if (continuity.getId() == null) {
                if (!continuity.validateData()) {
                    return SOMETHING_WENT_WRONG;
                }

                if (!continuityDAO.insert(continuity)) {
                    return SOMETHING_WENT_WRONG;
                }
            }

            continuity_id = continuity.getId();
        }

        

        Note note = this.DAO.create(note_text);
        note.setUniverseId(universe.getId());
        note.setContinuityId(continuity_id);

        //TODO possibly change in Note.java, since we know universe_id and continuity_id are valid
        validateText(note_text);

        // try to insert Note into database
        try {
            if (!this.DAO.insert(note)) {
                return SOMETHING_WENT_WRONG;
            }
        } catch (DMLException e) {
            return SOMETHING_WENT_WRONG;
        }

        TagDAO tagDAO = new TagDAO();

        // try to attach tags to Note
        for (Tag tag : tags) {
            try {
                if (tag.getId() == null) {
                    if (!tag.validateData()) {
                        return_value = SOMETHING_WENT_SLIGHTLY_WRONG;
                        continue;
                    }

                    if (!tagDAO.insert(tag)) {
                        return_value = SOMETHING_WENT_SLIGHTLY_WRONG;
                    }
                }

                if (!tagDAO.addNoteTagRelationship(note.getId(), tag.getId())) {
                    return_value = SOMETHING_WENT_SLIGHTLY_WRONG;
                }
                
            } catch (DMLException e) {
                return_value = SOMETHING_WENT_SLIGHTLY_WRONG;
            }
        }

        return return_value;
    }

    /**
     * get all notes tagged by Tag tag for specified universe and continuity
     * @param tag
     * @param universe_id
     * @param continuity_id
     * @return ArrayList<Note>
     */
    public ArrayList<Note> getNotesByTag(Tag tag, int universe_id, int continuity_id) {
        try {
            return this.DAO.getNotesByTag(tag.getId(), universe_id, continuity_id);
        } catch (DQLException e) {
            return null;
        }
    }

    /**
     * gets all Notes in specified universe and continuity
     * @param universe_id
     * @param continuity_id
     * @return ArrayList<Note>
     */
    public ArrayList<Note> getNotesByUniverse(int universe_id, int continuity_id) {
        try {
            ArrayList<Note> notes = this.DAO.getNotesBySubstringAndTags(
                "", new int[]{}, universe_id, continuity_id);
            return notes;
        } catch (DQLException e) {
            return null;
        }
    }

    /**
     * search notes containing substring, tagged by all tags specified, in the given universe and continuity
     * @param substring
     * @param tags
     * @param universe_id
     * @param continuity_id
     * @return
     * @throws BadDataException
     */
    public ArrayList<Note> searchNotes(String substring, ArrayList<Tag> tags, int universe_id, int continuity_id) throws BadDataException {
        try {
            if (substring == null) {
                throw new BadDataException("substring cannot be null");
            }
            int[] tag_ids = new int[tags.size()];
            
            for (int i = 0; i < tags.size(); i++) {
                tag_ids[i] = tags.get(i).getId();
            }

            ArrayList<Note> notes = this.DAO.getNotesBySubstringAndTags(substring, tag_ids, universe_id, continuity_id);
            return notes;
        } catch (DQLException e) {
            return null;
        }
    }
}
