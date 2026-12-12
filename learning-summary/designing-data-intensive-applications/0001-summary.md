# Operational vs Analytical Systems — Key Learning Points

Source: *Designing Data-Intensive Applications* (early chapter on transaction processing vs analytics).

## Who works with the data

- **Backend engineers** build services that read and update data for external users, or for other internal services.
- **Business analysts** produce reports (business intelligence) so management can decide what to do next.
- **Data scientists** look for new patterns and build data-driven product features: recommendations, risk scores, spam filters, search ranking.
- Analysts and data scientists share two habits: they study data that operational systems already produced, and they usually do not change that source data. They may build **derived datasets** from it.
- **Data engineers** connect operational and analytical systems and own the wider data infrastructure.
- **Analytics engineers** model and transform data so analysts and data scientists can use it.
- Most people specialize on one side. Understanding both matters because data moves through both during its life in an organization.

## Two kinds of systems

- **Operational systems** are where data is created. Application code reads and writes the database in response to user actions.
- **Analytical systems** hold a read-only copy of operational data, shaped for analysis by analysts and data scientists.
- They are usually kept separate. The rest of the chapter explains why.

## OLTP vs OLAP

- **Transaction** originally meant a commercial event (a sale, an order, a payroll payment). The word stuck for any group of reads and writes that form one logical unit. Here it is used loosely for low-latency reads and writes. The precise definition comes later (Chapter 8).
- **Online transaction processing (OLTP)** is the interactive pattern: look up a few records by key (**point query**), then insert, update, or delete based on user input. Social posts, game moves, and address-book contacts follow the same pattern as classic business transactions.
- **Online analytical processing (OLAP)** scans a large number of records and returns aggregates (count, sum, average), not the individual rows. Examples: store revenue for January, extra banana sales during a promotion, which baby food is bought with a given diaper brand.
- “Online” in OLAP means analysts explore interactively, not only through fixed reports. The OLTP/OLAP boundary is not always sharp.

| Property | Operational (OLTP) | Analytical (OLAP) |
| --- | --- | --- |
| Main read | Point queries by key | Aggregates over many records |
| Main write | Create, update, delete single records | Bulk import (ETL) or an event stream |
| Human user | End user of a web or mobile app | Internal analyst, for decisions |
| Machine use | Check whether an action is allowed | Detect fraud or abuse patterns |
| Queries | Fixed, written into the application | Ad hoc exploration |
| Volume | Many small queries | Few, each complex |
| What the data is | Current state | History of events over time |
| Typical size | Gigabytes to terabytes | Terabytes to petabytes |

- OLTP users are not given free-form SQL. Custom queries can leak data they should not see, or run so expensively that other users slow down. Queries are mostly baked into application code; one-off SQL is for maintenance and troubleshooting.
- Analytical databases let users write SQL, or generate it from tools such as Tableau, Looker, or Power BI.
- **Product analytics / real-time analytics** (Pinot, Druid, ClickHouse) sits in between: aggregate queries inside a user-facing product, ingesting continuously, optimized for low latency. Traditional OLAP loads in batches and optimizes for throughput.

## Why a data warehouse exists

- Early on, the same database served both transactions and analytics. SQL handles both.
- From the late 1980s, companies moved analytics onto a separate database: the **data warehouse**.
- A large company can have dozens or hundreds of OLTP systems (website, checkout, inventory, routing, suppliers, HR). Each is complex and mostly independent.
- Querying those systems directly is a poor fit:
  - **Data silos** — the facts you need live in several systems and are hard to join in one query.
  - OLTP schemas and layouts are a poor match for analytical queries (star and snowflake schemas come later).
  - Heavy scans hurt the latency of the live application.
  - Operational systems may sit on a network analysts are not allowed to reach, for security or compliance.
- The warehouse is a separate database analysts can query freely without touching OLTP. It stores data differently so analytical scans are cheap.
- It holds a read-only copy of data from the company’s OLTP systems.
- **ETL** (extract–transform–load): pull data (periodic dump or a stream of updates), reshape it into an analysis-friendly schema, clean it, load it. **ELT** swaps the last two steps: load first, transform inside the warehouse.
- Sources can be external SaaS (CRM, email marketing, card processing) reachable only through the vendor API. Loading that data into your warehouse unlocks analyses the API cannot express. Connectors such as Fivetran, Singer, and Airbyte do this work.
- **HTAP** (hybrid transactional/analytical processing) tries to do OLTP and analytics in one system with no ETL. Many HTAP products still hide an OLTP engine plus a separate analytical engine behind one interface, so the split still matters.
- HTAP does not replace the warehouse. Good practice is one database per operational service (often hundreds) and **one** warehouse so analysts can combine them. HTAP fits when one application must both scan many rows and read or update single records at low latency — fraud detection is the usual example.
- This split is part of a larger pattern: general-purpose systems are fine at small scale; at large scale, systems specialize for one workload.

## From warehouse to data lake

- A warehouse is usually relational and queried with SQL, often through BI tools. That suits business analysts.
- It suits data scientists less well. Typical work:
  - **Feature engineering** — turn table rows into numerical vectors or matrices (features) so a model trains well. The transforms are custom code that SQL expresses poorly.
  - **NLP and computer vision** — pull structure out of text (sentiment, topics) or images.
- ML operators in SQL and ML on a relational base exist, but many data scientists prefer Pandas, scikit-learn, R, or Spark.
- A **data lake** is a central store of anything that might be useful for analysis, copied from operational systems. Unlike a warehouse, it does not impose a file format, data model, or schema. Contents can be Avro or Parquet records, or text, images, video, sensor data, matrices, feature vectors, genomes, and so on. Object storage makes this cheaper than a relational warehouse.
- ETL has widened into **data pipelines**. The lake is often a stop between operational systems and the warehouse: it keeps data **raw**, and each consumer transforms it for their own use. That idea is called the **sushi principle**: raw data is better.

## Beyond the lake

- Mature analytics teams treat pipelines as something to operate, not only to build (**DataOps**). Drivers include governance, privacy, and laws such as GDPR and CCPA.
- Analytics data increasingly arrives as **event streams**, not only files and tables. Batch jobs can be rerun on a schedule (for example daily). Stream processing can react in seconds, which matters for blocking fraud or abuse.
- **Reverse ETL** sends analytical outputs back into operational systems. A model trained in the analytical world is deployed so the product can recommend “people who bought X also bought Y.” Deployment tools include TFX, Kubeflow, and MLflow.

## Systems of record vs derived data

This cut is separate from operational vs analytical. It describes **where a fact is authoritative**, and how data flows.

- **System of record** (source of truth): the canonical copy. New input is written here first. Each fact is stored once, typically normalized. If another system disagrees, the system of record wins.
- **Derived data**: produced by transforming data that already exists elsewhere. If you lose it, you can rebuild it. Examples: caches, denormalized values, indexes, materialized views, transformed representations, trained models.
- Derived data is redundant by definition, and still necessary: it makes reads fast, and one source can feed several views of the same facts.
- Analytical systems are almost always derived: they consume data created somewhere else.
- An operational service usually mixes both. The primary database is the system of record. Indexes and caches are derived, and they answer reads the system of record handles poorly.
- A database, storage engine, or query language is **not** inherently one or the other. The label comes from how the application uses it. Being explicit about which dataset is derived from which other dataset makes the architecture understandable.
- Derived data must be updated when the system of record changes. Many databases assume they are the only store, so they make that propagation hard. Data pipelines (Chapter 11) are the way to compose several systems into something none of them can do alone.
