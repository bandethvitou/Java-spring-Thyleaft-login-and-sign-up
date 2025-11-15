package com.example.login_and_sign_out_part_2.controller;


import com.example.login_and_sign_out_part_2.model.InfoModel;
import com.example.login_and_sign_out_part_2.repository.InfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/info")
public class InforController
{

    @Autowired
    private InfoRepository infoRepository;

    @GetMapping
    public List<InfoModel> getAllInformation() {
        return infoRepository.findAll();
    }

    @PostMapping
    public InfoModel createUser(@RequestBody InfoModel user) {
        return infoRepository.save(user);
    }

    @GetMapping("/{id}")
    public InfoModel getUserById(@PathVariable Long id) {
        return infoRepository.findById(id).orElse(null);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        infoRepository.deleteById(id);
    }

}
