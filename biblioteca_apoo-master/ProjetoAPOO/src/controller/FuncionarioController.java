package controller;

import Service.FuncionarioService;
import model.Funcionario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/funcionarios")
@CrossOrigin(origins = "*")
public class FuncionarioController {

    @Autowired
    private FuncionarioService funcionarioService;

    @GetMapping
    public List<Funcionario> listar() {
        return funcionarioService.listarFuncionarios();
    }

    @PostMapping
    public ResponseEntity<String> cadastrar(@RequestBody Funcionario func) {
        boolean sucesso = funcionarioService.cadastrarFuncionario(func);
        return sucesso ? ResponseEntity.ok("Funcionário cadastrado") : ResponseEntity.badRequest().body("Erro ao cadastrar");
    }

    // --- MÉTODOS QUE FALTAVAM ---

    @PutMapping("/{cpf}")
    public ResponseEntity<String> atualizar(@PathVariable String cpf, @RequestBody Funcionario func) {
        boolean sucesso = funcionarioService.atualizarFuncionario(cpf, func);
        if (sucesso) {
            return ResponseEntity.ok("Funcionário atualizado com sucesso!");
        }
        return ResponseEntity.badRequest().body("Erro ao atualizar. Verifique os dados.");
    }

    @DeleteMapping("/{cpf}")
    public ResponseEntity<String> excluir(@PathVariable String cpf) {
        boolean sucesso = funcionarioService.excluirFuncionario(cpf);
        if (sucesso) {
            return ResponseEntity.ok("Funcionário excluído com sucesso!");
        }
        return ResponseEntity.badRequest().body("Erro ao excluir.");
    }
}