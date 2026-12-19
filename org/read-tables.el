;; -*- lexical-binding: t; -*-

(require 'org)

(defun keyboard-row(rowN)
  "reads table from keyboard.org"
(with-current-buffer(find-file-noselect "../keyboard.org")
  (let((table-name(format "on-screen-row-%d" rowN)))
(list
(mapcar #'substring-no-properties(org-table-get-remote-range table-name "@1$<..@1$>"))
(mapcar #'substring-no-properties(org-table-get-remote-range table-name "@2$<..@2$>"))))))

(defun run-init-block (&optional block-name params)
  "runs named code block"
  (or
   (org-babel-goto-named-src-block (or block-name "init"))
   (org-babel-execute-src-block nil nil params)))
