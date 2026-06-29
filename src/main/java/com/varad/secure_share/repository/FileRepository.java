package com.varad.secure_share.repository;

import com.varad.secure_share.entity.FileEntity;
import com.varad.secure_share.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileRepository
        extends JpaRepository<FileEntity, Long> {

    List<FileEntity> findByOwner(User owner);
}