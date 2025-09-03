package com.example.userservice.controller;

import com.example.userservice.api.dto.UserRequestDTO;
import com.example.userservice.api.dto.UserResponseDTO;
import com.example.userservice.api.factories.UserResponseFactory;
import com.example.userservice.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;
    UserResponseFactory  userResponseFactory;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/username/{username}")
    public UserResponseDTO findByUserName(@PathVariable String username) {
        return userService.findByUserName(username)
                .map(userResponseFactory::toUserResponseDTO)
                .orElseThrow(() -> {
                    log.error( "user({}) not found", username);
                    return new IllegalArgumentException("User not found");
                });
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{id}")
    public UserResponseDTO findByUserId(@PathVariable Long id){
        return userService.findByUserId(id)
                .map(userResponseFactory::toUserResponseDTO)
                .orElseThrow(() ->{
                    log.error( "userId({}) not found", id);
                    return new IllegalArgumentException("User not found");
                });
    }
    @PreAuthorize("hasAnyRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id){
        log.debug("delete({})", id);
        userService.deleteUser(id);
    }
    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping("/email/{email}")
    public boolean existsByEmail(@PathVariable String email){
        log.debug("existsByEmail({})", email);
        return userService.existsByEmail(email);
    }
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/exists/username/{username}")
    public boolean existsByUsername(@PathVariable String username) {
        log.debug("existsByUsername({})", username);
        return userService.existsByUsername(username);
    }


    //    @PostMapping("/create")
//    public UserResponseDTO createUser(@RequestBody UserRequestDTO userRequestDTO){
//        return userService.createUser(userRequestDTO);
//    }

//    @PutMapping("/update/{id}")
//    public UserResponseDTO updateUser(@PathVariable Long id, @RequestBody UserRequestDTO userRequestDTO){
//        return userService.updateUser(id, userRequestDTO);
//    }
}
