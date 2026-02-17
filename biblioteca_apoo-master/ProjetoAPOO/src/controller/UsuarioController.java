package controller;

import Service.UsuarioService;
import Service.FuncionarioService;
import model.Usuario;
import model.Funcionario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private FuncionarioService funcionarioService;

    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.listarUsuarios();
    }

    @PostMapping("/cadastro")
    public ResponseEntity<String> cadastrar(@RequestBody Usuario usuario) {
        boolean sucesso = usuarioService.cadastrarUsuario(usuario);
        return sucesso ? ResponseEntity.ok("Cadastrado com sucesso") : ResponseEntity.badRequest().body("Erro ao cadastrar");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        String cpf = loginData.get("cpf");
        String senha = loginData.get("senha");

        // 1. Tenta logar como USUÁRIO
        Usuario user = usuarioService.login(cpf, senha);
        if (user != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("nome", user.getNome());
            response.put("cpf", user.getCpf());
            response.put("tipoUsuario", "COMUM");
            return ResponseEntity.ok(response);
        }

        // 2. Tenta logar como FUNCIONÁRIO
        Funcionario func = funcionarioService.login(cpf, senha);
        if (func != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("nome", func.getNome());
            response.put("cpf", func.getCpf());

            String cargo = func.getCargo().toUpperCase();
            if (cargo.equals("ADMIN") || cargo.equals("GERENTE") || cargo.equals("ADMINISTRADOR")) {
                response.put("tipoUsuario", "ADMIN");
            } else {
                response.put("tipoUsuario", "FUNCIONARIO");
            }

            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(401).body("Credenciais inválidas");
    }

    // --- NOVOS MÉTODOS ---

    @PutMapping("/{cpf}")
    public ResponseEntity<String> atualizar(@PathVariable String cpf, @RequestBody Usuario usuario) {
        boolean sucesso = usuarioService.atualizarUsuario(cpf, usuario);
        if (sucesso) {
            return ResponseEntity.ok("Usuário atualizado com sucesso.");
        }
        return ResponseEntity.badRequest().body("Erro ao atualizar usuário.");
    }

    @DeleteMapping("/{cpf}")
    public ResponseEntity<String> excluir(@PathVariable String cpf) {
        boolean sucesso = usuarioService.excluirUsuario(cpf);
        if (sucesso) {
            return ResponseEntity.ok("Usuário excluído com sucesso.");
        }
        return ResponseEntity.badRequest().body("Erro ao excluir usuário.");
    }
}