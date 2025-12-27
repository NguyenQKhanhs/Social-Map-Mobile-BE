package com.example.Social.Map.controller.User_Contro;

import com.example.Social.Map.dto.ApiResponse;
import com.example.Social.Map.dto.User.GetUser_Dto;
import com.example.Social.Map.dto.User.UpdateUser_DTO;
import com.example.Social.Map.model.Client.Users;
import com.example.Social.Map.service.Client.UsersService;
import com.example.Social.Map.utils.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("KT_Dev/users")
public class Users_Controller {
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    @Autowired
    private UsersService usersService;

    @PatchMapping("update")
    @ResponseBody
    //cập nhật người dùng
    public ResponseEntity<?>  updateUser( @RequestHeader("Authorization") String authHeader,
                                          @RequestBody UpdateUser_DTO dto){
        try{

            String token = jwtTokenUtil.get_token_authHeader_Bearer(authHeader);
            String email = jwtTokenUtil.extractUsername(token);
            Users users = usersService.getUserByEmail(email);
            if(users==null){
                ApiResponse<Void> apiResponse = ApiResponse.notFound("User does not exist");
                return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);
            }



            if(dto.getAvatar_url()!=null){
                users.setAvatar_url(dto.getAvatar_url());
            }
            if(dto.getUsername()!=null){
                users.setUsername(dto.getUsername());
            }
            if(dto.getFull_name()!=null){
                users.setFull_name(dto.getFull_name());
            }
            if (dto.getGender()!=null){
                users.setGender(dto.getGender());
            }
            if(dto.getBio()!=null){
                users.setBio(dto.getBio());
            }
            usersService.updateUsers(users);
            ApiResponse<UpdateUser_DTO> apiResponse = ApiResponse.success(dto,"User update successful");
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);


        } catch (Exception e) {
            throw new RuntimeException(e);

        }
    };
    @GetMapping("my")
    public ResponseEntity<?> getUser(@RequestHeader("Authorization") String authHeader){
        try{
            System.out.println("CC");
            String token = jwtTokenUtil.get_token_authHeader_Bearer(authHeader);
            System.out.println(jwtTokenUtil.extractUsername(token));
            String email = jwtTokenUtil.extractUsername(token);
            Users users = usersService.getUserByEmail(email);

            Users users1 = usersService.getUserByEmail(email);
            if(users==null){
                ApiResponse<Void> apiResponse = ApiResponse.notFound("User does not exist");
                return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);
            }
            GetUser_Dto new_user = new GetUser_Dto(
                    users1.getId(),
                    users1.getUsername(),
                    users1.getFull_name(),
                    users1.getAvatar_url(),
                    users1.getGender(),
                    users1.getBio(),
                    users1.getDate_of_birth(),
                    users1.getCoins());

            ApiResponse<GetUser_Dto>  apiResponse = ApiResponse.success(new_user,"User get successful");
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);



        }catch(Exception e){
            throw new RuntimeException(e);
        }
    }


    @GetMapping("find/{email}")
    public ResponseEntity<?> get_User_byEmail(@PathVariable("email") String email) {
        try {
            // 1. Tìm kiếm User bằng email từ đường dẫn
            Users user = usersService.getUserByEmail(email);

            // 2. Xử lý trường hợp User không tồn tại (Failure Case)
            if (user == null) {
                // Sử dụng <Void> cho ApiResponse khi không có dữ liệu trả về
                ApiResponse<Void> apiResponse = ApiResponse.notFound("User does not exist");
                return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);
            }

            // 3. Xử lý trường hợp thành công (Success Case)
            // Tạo DTO để trả về
            GetUser_Dto new_user_dto = new GetUser_Dto(
                    user.getId(),
                    user.getUsername(),
                    user.getFull_name(),
                    user.getAvatar_url(),
                    user.getGender(),
                    user.getBio(),
                    user.getDate_of_birth(),
                    user.getCoins()
            );

            // Tạo ApiResponse thành công với kiểu Generic là <GetUser_Dto>
            ApiResponse<GetUser_Dto> apiResponse = ApiResponse.success(new_user_dto, "Find successful users.");

            // Trả về ResponseEntity với Status 200 OK
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (Exception e) {
            // Xử lý lỗi hệ thống hoặc các lỗi khác
            throw new RuntimeException(e);
        }
    }



}
