SELECT consultation_id, COUNT(*) AS occurrences
FROM facture
GROUP BY consultation_id
HAVING COUNT(*) > 1;

SELECT p.facture_id, SUM(p.montant) AS montant_encaisse, f.total
FROM paiement p
JOIN facture f ON f.id = p.facture_id
GROUP BY p.facture_id, f.total
HAVING SUM(p.montant) > f.total;

SELECT f.id, f.consultation_id
FROM facture f
LEFT JOIN dentalsoft.consultation c ON c.id = f.consultation_id
WHERE c.id IS NULL;

SELECT p.id, p.auteur_id
FROM paiement p
LEFT JOIN dentalsoft.utilisateur u ON u.id = p.auteur_id
WHERE u.id IS NULL;

SELECT c.id, c.auteur_id
FROM charge c
LEFT JOIN dentalsoft.utilisateur u ON u.id = c.auteur_id
WHERE u.id IS NULL;
