-- INSERT INTO utilisateur (
--     prenom, nom, date_naissance, nationalite, etat_civil, nbr_enfants,
--     email, telephone, adresse, matricule, idservice,
--     prenom_contact, nom_contact, email_contact, telephone_contact
-- ) VALUES (
--     'Jean', 'Dupont', '1990-05-10', 'Française', 1, 2,
--     'jean.dupont@example.com', '+33123456789', '12 rue de Paris, Lyon', 'MAT12345', 101,
--     'Marie', 'Dupont', 'marie.dupont@example.com', '+33987654321'
-- );


-- INSERT INTO experience (id_user, entreprise, poste, date_debut, date_fin, description)
-- VALUES
-- (1, 'Google', 'Software Engineer', '2020-01-01', '2022-06-30', 'Développement de solutions cloud.'),
-- (1, 'Amazon', 'Backend Developer', '2018-05-01', '2019-12-31', 'Implémentation de microservices.'),
-- (1, 'Microsoft', 'Data Analyst', '2016-09-01', '2018-04-30', 'Analyse de données et reporting.'),
-- (1, 'Facebook', 'Frontend Developer', '2014-07-01', '2016-08-31', 'Développement d’interfaces web réactives.'),
-- (1, 'IBM', 'Intern', '2013-01-01', '2014-06-30', 'Stage en développement logiciel.');

-- INSERT INTO competence (id_user, titre, description)
-- VALUES
-- (1, 'Java', 'Développement d’applications backend avec Spring Boot'),
-- (1, 'SQL', 'Maîtrise de PostgreSQL et optimisation de requêtes');


-- INSERT INTO formation (id_user, intitule, ecole, diplome, date_debut, date_fin)
-- VALUES
-- (1, 'Master Informatique', 'Université de Dakar', 'Master en Génie Logiciel', '2015-10-01', '2017-07-15'),
-- (1, 'Licence Informatique', 'Université de Dakar', 'Licence en Informatique', '2012-10-01', '2015-07-15');

-- INSERT INTO nomination (id_user, titre, description, date_nomination, id_document)
-- VALUES
-- (1, 'Employé du Mois', 'Récompense pour performances exceptionnelles', '2021-05-01', 101),
-- (1, 'Meilleur Développeur', 'Distinction interne pour innovation technique', '2020-11-01', 102);



-- INSERT INTO public.service( code, direction, nom, sigle, parent)
-- VALUES (12,'DGID', 'DGID', 'DGID', NULL);
--
-- INSERT INTO public.service( code, direction, nom, sigle, parent)
-- VALUES (1,'DGE', 'DGE', 'DGE', 1);
--
-- INSERT INTO public.service( code, direction, nom, sigle, parent)
-- VALUES (2,'DME', 'DME', 'DME', 1);
--
-- INSERT INTO public.service( code, direction, nom, sigle, parent)
-- VALUES (3,'DIE', 'DIE', 'DIE', 1);

-- INSERT INTO public.etat_civil(
--     code, description)
-- VALUES ( 1, 'CODE 1');
--
-- INSERT INTO public.etat_civil(
--     code, description)
-- VALUES ( 2, 'CODE 2');
-- ALTER TABLE dossier_medical DROP CONSTRAINT fkrqnoje1f2l2fk6x9tjbs21886;
