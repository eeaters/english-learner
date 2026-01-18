package com.englishlearner.identity.invitation;

import com.englishlearner.common.dto.ApiResponse;
import com.englishlearner.identity.invitation.dto.CreateInvitationRequest;
import com.englishlearner.identity.invitation.dto.InvitationResponse;
import com.englishlearner.identity.invitation.dto.ValidateInvitationRequest;
import com.englishlearner.identity.invitation.dto.ValidateInvitationResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {
    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping("/validate")
    public ApiResponse<ValidateInvitationResponse> validate(@Valid @RequestBody ValidateInvitationRequest request) {
        InvitationCode invitation = invitationService.validate(request.code());
        ValidateInvitationResponse response = new ValidateInvitationResponse(
            true,
            invitation.getCode(),
            invitation.getMaxUses(),
            invitation.getUsedCount()
        );
        return ApiResponse.success(response);
    }

    @PostMapping
    public ApiResponse<InvitationResponse> create(@Valid @RequestBody CreateInvitationRequest request, Principal principal) {
        InvitationCode invitation = invitationService.create(principal.getName(), request.maxUses(), request.validDays());
        return ApiResponse.created("邀请码生成成功", toResponse(invitation));
    }

    @GetMapping
    public ApiResponse<List<InvitationResponse>> list(Principal principal) {
        List<InvitationResponse> items = invitationService.listByCreator(principal.getName()).stream()
            .map(this::toResponse)
            .toList();
        return ApiResponse.success(items);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") String id, Principal principal) {
        invitationService.delete(id, principal.getName());
        return ApiResponse.success(null);
    }

    private InvitationResponse toResponse(InvitationCode invitation) {
        return new InvitationResponse(
            invitation.getId(),
            invitation.getCode(),
            invitation.getMaxUses(),
            invitation.getUsedCount(),
            invitation.getExpiresAt(),
            invitation.getCreatedAt()
        );
    }
}
