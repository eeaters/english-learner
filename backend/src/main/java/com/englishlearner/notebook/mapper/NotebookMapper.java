package com.englishlearner.notebook.mapper;

import com.englishlearner.notebook.Notebook;
import com.englishlearner.notebook.dto.NotebookDetailResponse;
import com.englishlearner.notebook.dto.NotebookSummaryResponse;
import com.englishlearner.notebook.dto.PublicNotebookDetailResponse;
import com.englishlearner.notebook.dto.PublicNotebookSummaryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NotebookMapper {
    @Mapping(source = "public", target = "isPublic")
    NotebookSummaryResponse toSummary(Notebook notebook);

    @Mapping(source = "public", target = "isPublic")
    NotebookDetailResponse toDetail(Notebook notebook);

    @Mapping(source = "public", target = "isPublic")
    PublicNotebookSummaryResponse toPublicSummary(Notebook notebook);

    @Mapping(source = "public", target = "isPublic")
    @Mapping(target = "isOwner", constant = "false")
    @Mapping(target = "isCloned", constant = "false")
    @Mapping(target = "isLiked", constant = "false")
    @Mapping(target = "isFavorited", constant = "false")
    @Mapping(target = "userRating", ignore = true)
    PublicNotebookDetailResponse toPublicDetail(Notebook notebook);
}
