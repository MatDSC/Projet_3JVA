INSERT INTO materiel
(nom, numero_inventaire, categorie, actif)
VALUES
    ('Micro cravate Sennheiser', 'MIC-001', 'AUDIO', TRUE);

INSERT INTO materiel
(nom, numero_inventaire, categorie, actif)
VALUES
    ('Micro main Shure SM58', 'MIC-002', 'AUDIO', TRUE);

INSERT INTO materiel
(nom, numero_inventaire, categorie, actif)
VALUES
    ('Caméra Sony ZV-E10', 'CAM-001', 'VIDEO', TRUE);

INSERT INTO materiel
(nom, numero_inventaire, categorie, actif)
VALUES
    ('Trépied vidéo Manfrotto', 'TRE-001', 'VIDEO', TRUE);

INSERT INTO materiel
(nom, numero_inventaire, categorie, actif)
VALUES
    ('Vidéoprojecteur Epson EB-W49', 'VP-001', 'PROJECTION', TRUE);

INSERT INTO materiel
(nom, numero_inventaire, categorie, actif)
VALUES
    ('Moniteur d''appoint Dell 24 pouces', 'ECR-001', 'INFORMATIQUE', TRUE);

INSERT INTO materiel
(nom, numero_inventaire, categorie, actif)
VALUES
    ('Hub USB-C Anker', 'INF-001', 'INFORMATIQUE', TRUE);

INSERT INTO materiel
(nom, numero_inventaire, categorie, actif)
VALUES
    ('Vidéoprojecteur Acer (réformé)', 'VP-000', 'PROJECTION', FALSE);

INSERT INTO emprunt
(materiel_id, emprunteur, date_emprunt,
 date_retour_prevue, date_retour)
VALUES
    (
        3,
        'Karim Benali',
        DATEADD('DAY', -3, CURRENT_DATE),
        DATEADD('DAY', 4, CURRENT_DATE),
        NULL
    );

INSERT INTO emprunt
(materiel_id, emprunteur, date_emprunt,
 date_retour_prevue, date_retour)
VALUES
    (
        5,
        'Léa Fabre',
        DATEADD('DAY', -1, CURRENT_DATE),
        DATEADD('DAY', 1, CURRENT_DATE),
        NULL
    );

INSERT INTO emprunt
(materiel_id, emprunteur, date_emprunt,
 date_retour_prevue, date_retour)
VALUES
    (
        1,
        'Sophie Martin',
        DATEADD('DAY', -20, CURRENT_DATE),
        DATEADD('DAY', -15, CURRENT_DATE),
        DATEADD('DAY', -14, CURRENT_DATE)
    );