// Pacote model
package model;

// Classe abstrata ItemBiblioteca
public abstract class ItemBiblioteca {
    private int id;
    private String titulo;
    private String autor;
    private int anoPublicacao;
    private boolean disponivel;

    // Construtores
    public ItemBiblioteca(int id, String titulo, String autor, int anoPublicacao) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.anoPublicacao = anoPublicacao;
        this.disponivel = true; // Sempre começa disponível
    }

    // Getters e Setters com encapsulamento
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public int getAnoPublicacao() { return anoPublicacao; }
    public void setAnoPublicacao(int anoPublicacao) { this.anoPublicacao = anoPublicacao; }

    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }

    // Métodos abstratos para polimorfismo
    public abstract String toString();
    public abstract double calcularMulta(int diasAtraso);
}

// Interface Emprestavel
interface Emprestavel {
    void emprestar();
    void devolver();
}

// Classe Livro (herança + implementação de interface)
class Livro extends ItemBiblioteca implements Emprestavel {
    private String genero;

    // Construtor com sobrecarga
    public Livro(int id, String titulo, String autor, int anoPublicacao, String genero) {
        super(id, titulo, autor, anoPublicacao);
        this.genero = genero;
    }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    @Override
    public void emprestar() {
        if (isDisponivel()) {
            setDisponivel(false);
            System.out.println("Livro emprestado: " + getTitulo());
        } else {
            System.out.println("Livro indisponível.");
        }
    }

    @Override
    public void devolver() {
        setDisponivel(true);
        System.out.println("Livro devolvido: " + getTitulo());
    }

    @Override
    public String toString() {
        return "Livro: " + getTitulo() + " - " + getAutor() + " (" + getAnoPublicacao() + ") - Gênero: " + genero;
    }

    @Override
    public double calcularMulta(int diasAtraso) {
        return diasAtraso * 1.0; // R$ 1 por dia, prazo 14 dias
    }
}

// Classe Revista (herança + implementação de interface)
class Revista extends ItemBiblioteca implements Emprestavel {
    private int edicao;

    // Construtor com sobrecarga
    public Revista(int id, String titulo, String autor, int anoPublicacao, int edicao) {
        super(id, titulo, autor, anoPublicacao);
        this.edicao = edicao;
    }

    public int getEdicao() { return edicao; }
    public void setEdicao(int edicao) { this.edicao = edicao; }

    @Override
    public void emprestar() {
        if (isDisponivel()) {
            setDisponivel(false);
            System.out.println("Revista emprestada: " + getTitulo());
        } else {
            System.out.println("Revista indisponível.");
        }
    }

    @Override
    public void devolver() {
        setDisponivel(true);
        System.out.println("Revista devolvida: " + getTitulo());
    }

    @Override
    public String toString() {
        return "Revista: " + getTitulo() + " - " + getAutor() + " (" + getAnoPublicacao() + ") - Edição: " + edicao;
    }

    @Override
    public double calcularMulta(int diasAtraso) {
        return diasAtraso * 1.0; // R$ 1 por dia, prazo 7 dias
    }
}

// Classe Usuario
class Usuario {
    private int id;
    private String nome;
    private String email;
    private List<ItemBiblioteca> itensEmprestados;

    // Construtor
    public Usuario(int id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.itensEmprestados = new ArrayList<>();
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public List<ItemBiblioteca> getItensEmprestados() { return itensEmprestados; }

    // Métodos de negócio com encapsulamento
    public boolean verificarLimite() {
        return itensEmprestados.size() < 3; // Limite de 3 itens
    }

    public void emprestarItem(ItemBiblioteca item) {
        if (verificarLimite() && item.isDisponivel()) {
            itensEmprestados.add(item);
            item.emprestar(); // Polimorfismo via interface
        } else {
            System.out.println("Limite atingido ou item indisponível.");
        }
    }

    public void devolverItem(ItemBiblioteca item, int diasAtraso) {
        if (itensEmprestados.contains(item)) {
            itensEmprestados.remove(item);
            item.devolver(); // Polimorfismo
            double multa = item.calcularMulta(diasAtraso); // Polimorfismo
            if (multa > 0) {
                System.out.println("Multa: R$ " + multa);
            }
        }
    }
}

// Classe Funcionario (herança de Usuario)
class Funcionario extends Usuario {
    private String cargo;

    // Construtor
    public Funcionario(int id, String nome, String email, String cargo) {
        super(id, nome, email);
        this.cargo = cargo;
    }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    // Métodos adicionais para funcionários
    public void adicionarItem(Biblioteca biblioteca, ItemBiblioteca item) {
        biblioteca.getItens().add(item);
        System.out.println("Item adicionado: " + item.getTitulo());
    }

    public void removerItem(Biblioteca biblioteca, ItemBiblioteca item) {
        biblioteca.getItens().remove(item);
        System.out.println("Item removido: " + item.getTitulo());
    }
}

// Pacote service
package service;

import model.*;
import java.util.*;

// Classe Biblioteca (composição)
public class Biblioteca {
    private String nome;
    private List<ItemBiblioteca> itens;
    private List<Usuario> usuarios;
    public static int contadorItensEmprestados = 0; // Atributo estático

    // Construtor
    public Biblioteca(String nome) {
        this.nome = nome;
        this.itens = new ArrayList<>();
        this.usuarios = new ArrayList<>();
    }

    // Getters
    public String getNome() { return nome; }
    public List<ItemBiblioteca> getItens() { return itens; }
    public List<Usuario> getUsuarios() { return usuarios; }

    // Métodos de negócio
    public void cadastrarUsuario(Usuario usuario) {
        usuarios.add(usuario);
    }

    public void cadastrarItem(ItemBiblioteca item) {
        itens.add(item);
    }

    public void emprestarItem(Usuario usuario, ItemBiblioteca item) {
        usuario.emprestarItem(item);
        if (!item.isDisponivel()) {
            contadorItensEmprestados++; // Atualiza contador estático
        }
    }

    public void devolverItem(Usuario usuario, ItemBiblioteca item, int diasAtraso) {
        usuario.devolverItem(item, diasAtraso);
        contadorItensEmprestados--; // Atualiza contador estático
    }

    // Método estático
    public static void relatorioItensDisponiveis(Biblioteca biblioteca) {
        System.out.println("Itens disponíveis:");
        for (ItemBiblioteca item : biblioteca.getItens()) {
            if (item.isDisponivel()) {
                System.out.println(item.toString());
            }
        }
        System.out.println("Total emprestados: " + contadorItensEmprestados);
    }
}

// Classe Main para demonstração
import model.*;
import service.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca("Biblioteca Central");

        // Criar itens (polimorfismo)
        Livro livro1 = new Livro(1, "Java POO", "Autor A", 2020, "Tecnologia");
        Revista revista1 = new Revista(2, "Revista Tech", "Autor B", 2021, 5);
        biblioteca.cadastrarItem(livro1);
        biblioteca.cadastrarItem(revista1);

        // Criar usuários
        Usuario usuario1 = new Usuario(1, "João", "joao@email.com");
        Funcionario func1 = new Funcionario(2, "Maria", "maria@email.com", "Bibliotecária");
        biblioteca.cadastrarUsuario(usuario1);
        biblioteca.cadastrarUsuario(func1);

        // Empréstimo (polimorfismo)
        biblioteca.emprestarItem(usuario1, livro1);
        biblioteca.emprestarItem(usuario1, revista1);

        // Devolução com multa
        biblioteca.devolverItem(usuario1, livro1, 2); // 2 dias de atraso

        // Relatório estático
        Biblioteca.relatorioItensDisponiveis(biblioteca);
    }
}