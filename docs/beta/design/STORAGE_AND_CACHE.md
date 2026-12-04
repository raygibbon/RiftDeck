# SAF and private staging

Proposed design; validate against actual implementation and existing milestone contracts.

Scan read-only, persistent grants, separate source locations. On launch resolve and stage verified private bytes atomically, keyed by content hash and engine-relevant version; safe reuse, cancellation, low-space recovery and bounded eviction. Never evict active dependencies or delete original content.

Acceptance requires the linked roadmap's applicable tests and independent review. No speculative rewrite or data-destructive migration.
