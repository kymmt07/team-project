package use_case.harvest;

import entity.HarvestRecord;

public interface HarvestRecordDataAccessInterface {

    /**
     * Looks up a player's record.
     * @param username the player
     * @return the record, or null if the player has none yet
     */
    HarvestRecord get(String username);

    void save(HarvestRecord record);
}