-- Sample data for dashboard charts
-- Insert sample employees
INSERT INTO employee (first_name, last_name, position, contract_type, hire_date, status) VALUES
('Alice', 'Dupont', 'Développeur', 'CDI', '2024-01-15', 'active'),
('Bob', 'Martin', 'Chef de projet', 'CDI', '2024-02-01', 'active'),
('Claire', 'Bernard', 'Designer', 'CDI', '2024-03-10', 'active'),
('David', 'Petit', 'Testeur', 'CDD', '2024-04-01', 'active');

-- Insert sample projects
INSERT INTO project (name, description, manager_id, deadline, status) VALUES
('Application ERP', 'Développement ERP MiaraTech', 2, '2024-12-31', 'active'),
('Site web corporate', 'Refonte du site web', 2, '2024-11-30', 'active'),
('Application mobile', 'App mobile pour clients', 1, '2025-01-15', 'active'),
('Migration base de données', 'Migration vers PostgreSQL', 2, '2024-10-31', 'completed');

-- Insert sample tasks
INSERT INTO task (project_id, title, description, assignee_id, status, deadline) VALUES
(1, 'Configuration base de données', 'Setup PostgreSQL et Flyway', 2, 'done', '2024-09-15'),
(1, 'Modèle Employee', 'Créer entité Employee avec JPA', 1, 'done', '2024-09-20'),
(1, 'Interface RH', 'Interface pour gestion employés', 1, 'in_progress', '2024-10-01'),
(1, 'Tests unitaires', 'Tests pour le module RH', 4, 'todo', '2024-10-15'),
(2, 'Design maquette', 'Créer maquette site web', 3, 'done', '2024-09-10'),
(2, 'Intégration HTML/CSS', 'Coder la maquette en HTML', 3, 'in_progress', '2024-10-05'),
(3, 'API REST mobile', 'Développer API backend', 1, 'todo', '2024-11-01'),
(4, 'Migration données', 'Migrer données existantes', 2, 'completed', '2024-09-30');

-- Insert sample work logs
INSERT INTO work_log (task_id, employee_id, hours, work_date) VALUES
(1, 2, 4.0, CURRENT_DATE - INTERVAL '6 days'),
(2, 1, 6.0, CURRENT_DATE - INTERVAL '5 days'),
(3, 1, 5.0, CURRENT_DATE - INTERVAL '4 days'),
(4, 4, 3.0, CURRENT_DATE - INTERVAL '3 days'),
(5, 3, 4.0, CURRENT_DATE - INTERVAL '2 days'),
(6, 3, 6.0, CURRENT_DATE - INTERVAL '1 day'),
(7, 1, 2.0, CURRENT_DATE),
(8, 2, 8.0, CURRENT_DATE);

-- Insert sample clients
INSERT INTO client (name, contact, email, phone) VALUES
('TechCorp', 'Jean Dupont', 'contact@techcorp.com', '+33123456789'),
('WebSolutions', 'Marie Martin', 'info@websolutions.fr', '+33198765432'),
('DataSys', 'Pierre Bernard', 'contact@datasys.com', '+33155556666');
