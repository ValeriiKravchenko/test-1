-- One logical database per service ("database per service"): services must not
-- read each other's tables; they integrate through APIs and events only.
-- All databases live in one PostgreSQL instance locally to keep the setup light.
-- In production each service would get its own database (and credentials).
CREATE DATABASE catalog;
CREATE DATABASE booking;
CREATE DATABASE payment;
CREATE DATABASE ai;

-- The AI service stores document embeddings in pgvector.
\connect ai
CREATE EXTENSION IF NOT EXISTS vector;
