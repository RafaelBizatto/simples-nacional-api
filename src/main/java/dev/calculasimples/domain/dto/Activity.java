package dev.calculasimples.domain.dto;

import java.util.List;

public record Activity(
    String codigo,
    Integer ordem,
    String descricao,
    String anexoSemFatorR,
    String anexoComFatorR,
    Boolean sujeitaFatorR,
    String rotuloAnexo,
    Boolean disponivel,
    List<String> anexosFaltantes,
    String modoFatorR,
    List<String> tpDocsAdmissiveis,
    Boolean admissivelNoDocumento,
    Boolean compativelComClassTrib) {}
