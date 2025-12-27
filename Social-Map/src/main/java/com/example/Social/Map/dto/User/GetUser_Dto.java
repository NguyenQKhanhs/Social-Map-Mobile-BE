package com.example.Social.Map.dto.User;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class GetUser_Dto {
    private int id ;
    private String username ;
    private String full_name;
    private String avatar_url;
    private String gender;
    private String bio;
    private LocalDate date_of_birth;
    private int coins;
}
