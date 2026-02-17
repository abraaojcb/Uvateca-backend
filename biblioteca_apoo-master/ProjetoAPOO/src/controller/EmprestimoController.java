package controller;

import Service.EmprestimoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/emprestimos")
@CrossOrigin(origins = "*")
public class EmprestimoController {

    @Autowired
    private EmprestimoService emprestimoService;

    @PostMapping
    public String criar(@RequestBody Map<String, Integer> dados) {
        // Espera receber JSON: { "idFuncionario": 1, "idUsuario": 2, "idLivro": 5 }
        int idFunc = dados.get("idFuncionario");
        int idUser = dados.get("idUsuario");
        int idLivro = dados.get("idLivro");
        return emprestimoService.realizarEmprestimo(idFunc, idUser, idLivro);
    }

    @GetMapping
    public List<Map<String, Object>> listar() {
        return emprestimoService.listarEmprestimosAtivos();
    }

    @PutMapping("/{id}/devolucao")
    public String devolver(@PathVariable int id) {
        return emprestimoService.registrarDevolucao(id);
    }

    @GetMapping("/usuario/{cpf}")
    public List<Map<String, Object>> listarPorUsuario(@PathVariable String cpf) {
        return emprestimoService.listarAlugueisPorCpf(cpf);
    }

}