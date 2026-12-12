package co.com.bancolombia.api.mapper;

import co.com.bancolombia.api.dto.request.CreateUserRequest;
import co.com.bancolombia.api.dto.request.PatchUserRequest;
import co.com.bancolombia.api.dto.request.UpdateUserRequest;
import co.com.bancolombia.api.dto.response.UserResponse;
import co.com.bancolombia.model.user.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserDtoMapper {

    User toModel(CreateUserRequest request);
    User toModel(UpdateUserRequest request);
    User toModel(PatchUserRequest request);

    UserResponse toResponse(User user);
}
