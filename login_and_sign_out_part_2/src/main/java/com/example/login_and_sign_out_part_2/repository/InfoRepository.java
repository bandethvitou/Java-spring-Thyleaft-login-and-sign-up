package com.example.login_and_sign_out_part_2.repository;

import com.example.login_and_sign_out_part_2.model.InfoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InfoRepository extends JpaRepository<InfoModel, Long> {
    List<InfoModel> findByRole(String role);

    InfoModel findByUsernameAndEmailAndPassword(String username, String email, String password);

    InfoModel findByUsername(String username);
    InfoModel findByEmail(String email);
}