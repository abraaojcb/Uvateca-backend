package model;

public class Livro {
    private String id_livro; // Adicionado para retorno do banco
    private String titulo;
    private String autor;
    private String genero;
    private String edicao;
    private String sinopse;
    private String isbn;
    private int ano_publicacao;
    private int quantidade_disponivel;
    private String imagemUrl;

    // Construtor Vazio Obrigatório
    public Livro() {}

    // Getters e Setters
    public String getId_livro() { return id_livro; }
    public void setId_livro(String id_livro) { this.id_livro = id_livro; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getEdicao() { return edicao; }
    public void setEdicao(String edicao) { this.edicao = edicao; }

    public String getSinopse() { return sinopse; }
    public void setSinopse(String sinopse) { this.sinopse = sinopse; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public int getAno_publicacao() { return ano_publicacao; }
    public void setAno_publicacao(int ano_publicacao) { this.ano_publicacao = ano_publicacao; }

    public int getQuantidade_disponivel() { return quantidade_disponivel; }
    public void setQuantidade_disponivel(int quantidade_disponivel) { this.quantidade_disponivel = quantidade_disponivel; }

    public String getImagemUrl() { return imagemUrl; }
    public void setImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl;}
}

