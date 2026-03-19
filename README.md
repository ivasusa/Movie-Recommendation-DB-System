# Movie Recommendation Database System

This project implements a database system for managing movies, users, and personalized recommendations.

## Features
- Users, movies, genres, and tags management
- Watchlists for users
- Rating system (1–10 scale)

## Business Logic
- Blocking extreme ratings (1 and 10) using triggers
- Reward system for users evaluating underrated movies (stored procedures)
- Favorite genres detection (avg rating ≥ 8)
- Personalized recommendations:
  - Highly rated popular movies
  - "Hidden gems" (low number of ratings but very high average)
- User specialization based on tags
- User profiling:
  - Curious (wide range of tags)
  - Focused (narrow range)
  - Undefined

## Technologies
- Java (JDBC / JPA)
- MS SQL Server

## Project Structure
- SQL scripts (schema, triggers, procedures)
- Java implementation (interfaces + logic)
- Database model diagram

## Notes
- Developed as part of the Software Tools for Databases course (ETF Belgrade)
