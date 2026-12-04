package ug.autoxpress.importing;

import ug.autoxpress.model.Tire;

import java.util.List;

/** What happened during an import: the good rows and the rejected rows (with reasons). */
public record ImportResult(List<Tire> imported, List<String> rejected) {
    public ImportResult {
        imported = List.copyOf(imported);   // defensive copies: the record stays immutable
        rejected = List.copyOf(rejected);
    }
}
