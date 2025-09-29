(ns core
  (:require [clj-http.client :as client]
            [clojure.data.json :as json]))

(defn make-step [access-token target]
  (fn [next-token]
    (let [params {"query" (str "restaurant in " target)
                  "key" access-token
                  "pagetoken" next-token
                  "radius" "1000"}
          places-url "https://maps.googleapis.com/maps/api/place/textsearch/json"]
      (->
        (client/get places-url {:accept :json :query-params params})
        :body
        (json/read-str :key-fn keyword)))))

(defn -main [& args]
  (let [access-token (first args)
        target (second args)
        step-f (make-step access-token target)]
    (prn (take 100  (iteration step-f {:vf :results :kf :next_page_token :initk nil :somef some?})))
                     ))

; get all results in one array, filter out closed restaurants
; (def csv-data (map (fn [r] [(:name r ) (:formatted_address r) (:rating r) (:user_ratings_total r)]) operational))
; (with-open [writer (io/writer "out-file.csv")]  (csv/write-csv writer csv-data))