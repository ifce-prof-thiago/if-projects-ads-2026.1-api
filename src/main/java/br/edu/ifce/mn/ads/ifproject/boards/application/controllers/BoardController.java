package br.edu.ifce.mn.ads.ifproject.boards.application.controllers;

import br.edu.ifce.mn.ads.ifproject._commons.UserLogged;
import br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.create.ICreateBoard;
import br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.delete.IDeleteBoard;
import br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.duplicate.IDuplicateBoard;
import br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.findBoardsByProject.IFindBoardsByProject;
import br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.read.IReadBoard;
import br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.update.IUpdateBoard;
import br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.update.IUpdateBoardColor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/boards")
public class BoardController {

    private final ICreateBoard createBoard;
    private final IReadBoard readBoard;
    private final IUpdateBoard updateBoard;
    private final IUpdateBoardColor updateBoardColor;
    private final IFindBoardsByProject findByProject;
    private final IDeleteBoard deleteBoard;
//    private final IArchiveBoard archiveBoard;
    private final IDuplicateBoard duplicateBoard;

    public BoardController(ICreateBoard createBoard,
                           IReadBoard readBoard,
                           IUpdateBoard updateBoard,
                           IUpdateBoardColor updateBoardColor,
                           IFindBoardsByProject findByProject,
                           IDeleteBoard deleteBoard,
//                           IArchiveBoard archiveBoard,
                           IDuplicateBoard duplicateBoard
    ) {
        this.createBoard = createBoard;
        this.readBoard = readBoard;
        this.updateBoard = updateBoard;
        this.updateBoardColor = updateBoardColor;
        this.findByProject = findByProject;
        this.deleteBoard = deleteBoard;
//        this.archiveBoard = archiveBoard;
        this.duplicateBoard = duplicateBoard;
    }

    public record DuplicateBoardPayload(String newBoardName) {
    }

    @PostMapping
    public ICreateBoard.CreateBoardOutput post(@RequestBody ICreateBoard.CreateBoardInput input) {
        return createBoard.execute(input);
    }

    @GetMapping(value = "/{id}")
    public IReadBoard.ReadBoardOutput get(@PathVariable UUID id) {
        return readBoard.execute(new IReadBoard.ReadBoardInput(id));
    }

    @PatchMapping(value = "/{id}")
    public IUpdateBoard.UpdateBoardOutput patch(@PathVariable UUID id, @RequestBody IUpdateBoard.UpdateBoardInput input) {
        return updateBoard.execute(id, input);
    }

    @PatchMapping(value = "/{id}/color")
    public IUpdateBoardColor.UpdateBoardColorOutput updateColor(
            @PathVariable UUID id,
            @Valid @RequestBody IUpdateBoardColor.UpdateBoardColorInput input
    ) {
        return updateBoardColor.execute(id, input);
    }

    @GetMapping(value = "/project/{projectId}")
    public IFindBoardsByProject.FindBoardsByProjectOutput getByProjectId(@PathVariable UUID projectId) {
        return findByProject.execute(new IFindBoardsByProject.FindBoardsByProjectInput(projectId));
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        deleteBoard.execute(id, UserLogged.id());
    }

//    @PatchMapping("{board_id}/archive")
//    public IArchiveBoard.ArchiveBoardOutput patch(
//            @PathVariable("board_id") UUID id
//    ) {
//        return archiveBoard.execute(id);
//    }

    @PostMapping(value = "/{id}/duplicate")
    @ResponseStatus(HttpStatus.CREATED)
    public IDuplicateBoard.DuplicateBoardOutput duplicate(
            @PathVariable UUID id,
            @RequestBody BoardController.DuplicateBoardPayload payload
    ) {
        var input = new IDuplicateBoard.DuplicateBoardInput(
                id,
                payload.newBoardName(),
                UserLogged.id()
        );

        return duplicateBoard.execute(input);
    }
}
