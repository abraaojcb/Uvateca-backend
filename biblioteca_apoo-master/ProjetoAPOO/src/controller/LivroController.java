package controller;

import Service.LivroService;
import model.Livro;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/livros")
@CrossOrigin(origins = "*")
public class LivroController {

    @Autowired
    private LivroService livroService;

    @GetMapping
    public List<Livro> listar() {
        return livroService.listarLivros();
    }

    @PostMapping
    public ResponseEntity<String> adicionar(@RequestBody Livro livro) {
        boolean sucesso = livroService.adicionarLivro(livro);
        return sucesso ? ResponseEntity.ok("Livro adicionado") : ResponseEntity.badRequest().body("Erro ao adicionar");
    }

    @DeleteMapping("/{isbn}")
    public ResponseEntity<String> excluir(@PathVariable String isbn) {
        boolean sucesso = livroService.excluirLivro(isbn);
        return sucesso ? ResponseEntity.ok("Livro excluído") : ResponseEntity.badRequest().body("Erro ao excluir");
    }
    // Adicione dentro de LivroController.java

    @PutMapping("/{isbn}")
    public ResponseEntity<String> atualizar(@PathVariable String isbn, @RequestBody Livro livro) {
        boolean sucesso = livroService.atualizarLivro(isbn, livro);
        if (sucesso) {
            return ResponseEntity.ok("Livro atualizado com sucesso!");
        } else {
            return ResponseEntity.badRequest().body("Erro ao atualizar. Verifique os dados.");
        }
    }
}