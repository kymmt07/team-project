package usecase.gallery;

import entity.GalleryRecord;

public interface GalleryRecordDataAccessInterface {

  GalleryRecord get(String username);

  void save(GalleryRecord record);
}
