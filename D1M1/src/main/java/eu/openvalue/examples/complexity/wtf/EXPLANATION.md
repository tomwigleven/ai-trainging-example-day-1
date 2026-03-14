# RedactioneelCommentaarCreatieFlowObjectsVisitor

This is a **2,160-line** Spring-managed class that uses the **Visitor pattern** to process editorial (redactioneel) commentary content as it gets checked into a content management system. Think of it as the "intake worker" that receives a batch of editorial objects (dossiers, document versions, links) and creates, updates, or deletes them in the database.

## The Visitor Pattern

The class extends `BEVisitorImpl` and overrides several `visit*` methods. Each method handles a specific type of incoming object from a "BE" (Business Event / Batch Element). The main visit methods are:

- **`visitCommentaarBE`** — stores a reference to the overall commentary batch being processed.
- **`visitBEDossier`** — creates or retrieves the **Dossier** (a folder/grouping of documents). If it already exists (identified by an Oracle IC ID), it updates it; otherwise it creates a new one.
- **`visitBERedactioneelDocumentVersie`** — the **core method** (~350 lines). Handles creating a new editorial document version or correcting an existing one. It validates uniqueness (no duplicate PUIDs), links the document to its dossier, manages parent-child inclusion relationships, resolves history links between versions, and handles "aangehaakt" (attached) commentary that must be linked to a legislation section (`OnderdeelVersie`).
- **`visitBERedactioneelDocument`** — handles the invariant (version-independent) editorial document.
- **`visitBEOnderdeelVersie`** — sets the current legislation section context, so subsequent document versions know what they're attached to.
- **`visitBEOutgoingSingularLink` / `visitBEOutgoingRangeLink`** — resolve outgoing links (references to legislation, jurisprudence, other commentary) using query-link syntax (`ql://...`) and attach them to the current domain object.

## Key Concepts

- **Cargo import mode** (`IsCargoImport`, `IsCargoIIIImport`, `IsCargoErrorSkip`): The class behaves differently during bulk data imports — it's more lenient, logging warnings instead of throwing exceptions for issues like missing link targets or duplicate documents.
- **Correction flow** (`correct()` method): When a document version already exists (has an Oracle IC ID) and is not new, it goes through a correction path that handles updates, deletions, history-chain management, and lock validation.
- **Inclusions** (`resolveInclusies`, `resolveParentInclusies`): Documents can include other documents (like a table of contents referencing child sections). These methods wire up those parent-child relationships in the content XML and the domain model.
- **`save()`**: After all visitor methods have run, this method persists all modified objects, filling in auto-generated commentary numbers for attached commentary types.

## Why it lives in the `wtf` package

This class is a textbook example of excessive complexity: a single class with 2,160 lines, 20+ autowired dependencies, deeply nested conditionals, and methods that mix validation, persistence, link resolution, XML manipulation, and error handling all in one place. It's used here as a teaching example of code that is hard to maintain and understand.
