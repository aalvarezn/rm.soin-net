package com.soin.sgrm.controller.qa;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.soin.sgrm.controller.BaseController;
import com.soin.sgrm.exception.Sentry;
import com.soin.sgrm.model.pos.PAuthority;
import com.soin.sgrm.model.pos.PUserInfo;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PAuthorityService;
import com.soin.sgrm.service.pos.PUserInfoService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/qa/users")
public class UsersQaController extends BaseController {
    
    public static final Logger logger = Logger.getLogger(UsersQaController.class);

    @Autowired
    PUserInfoService pUserInfoService;
    
    @Autowired
    PAuthorityService pAuthorityService;

    @RequestMapping(value = {"", "/"}, method = RequestMethod.GET)
    public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session) {
        return "/qa/usersQa";
    }

    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public JsonSheet<UserQaDto> listUsers(HttpServletRequest request, Locale locale, Model model) {
        JsonSheet<UserQaDto> usersQa = new JsonSheet<>();
        try {
            List<PUserInfo> allUsers = pUserInfoService.findAllActive(); // Asumiendo que existe este método
            
            // Convertir a DTO con información de roles QA
            List<UserQaDto> usersQaDto = allUsers.stream()
                .map(this::convertToUserQaDto)
                .collect(Collectors.toList());
            
            usersQa.setData(usersQaDto);
            return usersQa;
            
        } catch (Exception e) {
            logger.log(MyLevel.RELEASE_ERROR, "Error al obtener usuarios QA: " + e.toString());
            e.printStackTrace();
        }
        return usersQa;
    }

    @RequestMapping(value = "/{userId}/roles", method = RequestMethod.PUT)
    @ResponseBody
    public JsonResponse updateUserQaRoles(@PathVariable Integer userId, @RequestBody UserRolesUpdateDto updateDto) {
        JsonResponse res = new JsonResponse();
        try {
            PUserInfo user = pUserInfoService.findUserInfoById(userId);
            if (user == null) {
                res.setStatus("error");
                res.setMessage("El usuario no existe.");
                return res;
            }

            // Obtener los nuevos roles QA
            Set<PAuthority> newQaRoles = updateDto.getQaRoleIds().stream()
                .map(roleId -> pAuthorityService.findById(roleId))
                .filter(role -> role != null && role.getName().startsWith("QA_"))
                .collect(Collectors.toSet());

            // Mantener los roles no-QA existentes y agregar los nuevos roles QA
            Set<PAuthority> currentNonQaRoles = user.getAuthorities().stream()
                .filter(auth -> !auth.getName().startsWith("QA_"))
                .collect(Collectors.toSet());

            // Combinar roles no-QA con los nuevos roles QA
            currentNonQaRoles.addAll(newQaRoles);
            user.setAuthorities(currentNonQaRoles);

            pUserInfoService.updateUserInfo(user);
            
            res.setStatus("success");
            res.setMessage("Roles QA actualizados correctamente para el usuario " + user.getUsername());
            
        } catch (Exception e) {
            Sentry.capture(e, "usersQa");
            res.setStatus("error");
            res.setMessage("Error al actualizar los roles QA del usuario");
            logger.log(MyLevel.RELEASE_ERROR, e.toString());
        }
        return res;
    }

    @RequestMapping(value = "/qa-roles", method = RequestMethod.GET)
    @ResponseBody
    public JsonSheet<RoleQaDto> listQaRoles() {
        JsonSheet<RoleQaDto> rolesQa = new JsonSheet<>();
        try {
            List<PAuthority> qaRoles = pAuthorityService.findByNameStartingWith("QA_");
            
            List<RoleQaDto> rolesQaDto = qaRoles.stream()
                .map(this::convertToRoleQaDto)
                .collect(Collectors.toList());
            
            rolesQa.setData(rolesQaDto);
            
        } catch (Exception e) {
            logger.log(MyLevel.RELEASE_ERROR, "Error al obtener roles QA: " + e.toString());
        }
        return rolesQa;
    }

    // Métodos de conversión
    private UserQaDto convertToUserQaDto(PUserInfo user) {
        UserQaDto dto = new UserQaDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setEmailAddress(user.getEmailAddress());
        dto.setActive(user.getActive());
        dto.setGitusername(user.getGitusername());
        
        // Extraer solo los roles QA
        List<String> qaRoles = user.getAuthorities().stream()
            .filter(auth -> auth.getName().startsWith("QA_"))
            .map(PAuthority::getName)
            .collect(Collectors.toList());
        dto.setQaRoles(qaRoles);
        
        // IDs de roles QA para el frontend
        List<Integer> qaRoleIds = user.getAuthorities().stream()
            .filter(auth -> auth.getName().startsWith("QA_"))
            .map(PAuthority::getId)
            .collect(Collectors.toList());
        dto.setQaRoleIds(qaRoleIds);
        
        return dto;
    }

    private RoleQaDto convertToRoleQaDto(PAuthority authority) {
        RoleQaDto dto = new RoleQaDto();
        dto.setId(authority.getId());
        dto.setName(authority.getName());
        dto.setDisplayName(authority.getName().replace("QA_", "").replace("_", " "));
        return dto;
    }

    // DTOs internos
    public static class UserQaDto {
        private Integer id;
        private String username;
        private String fullName;
        private String emailAddress;
        private String gitusername;
        private Boolean active;
        private List<String> qaRoles;
        private List<Integer> qaRoleIds;
        
        // Getters y setters
        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        
        public String getEmailAddress() { return emailAddress; }
        public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }
        
        public String getGitusername() { return gitusername; }
        public void setGitusername(String gitusername) { this.gitusername = gitusername; }
        
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
        
        public List<String> getQaRoles() { return qaRoles; }
        public void setQaRoles(List<String> qaRoles) { this.qaRoles = qaRoles; }
        
        public List<Integer> getQaRoleIds() { return qaRoleIds; }
        public void setQaRoleIds(List<Integer> qaRoleIds) { this.qaRoleIds = qaRoleIds; }
    }

    public static class RoleQaDto {
        private Integer id;
        private String name;
        private String displayName;
        private String description;
        
        // Getters y setters
        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class UserRolesUpdateDto {
        private Integer userId;
        private List<Integer> qaRoleIds;
        
        public Integer getUserId() { return userId; }
        public void setUserId(Integer userId) { this.userId = userId; }
        
        public List<Integer> getQaRoleIds() { return qaRoleIds; }
        public void setQaRoleIds(List<Integer> qaRoleIds) { this.qaRoleIds = qaRoleIds; }
    }
    
}
