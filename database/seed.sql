USE dentalsoft;

INSERT INTO role (code, libelle) VALUES
    ('ADMIN', 'Administrateur'),
    ('MEDECIN', 'Médecin'),
    ('SECRETAIRE', 'Secrétaire')
ON DUPLICATE KEY UPDATE code = role.code;

INSERT INTO cabinet (id, nom) VALUES (1, 'Cabinet de démonstration DentalSoft')
ON DUPLICATE KEY UPDATE id = cabinet.id;
