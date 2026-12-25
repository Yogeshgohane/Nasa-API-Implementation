package com.openapi.nasa.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.openapi.nasa.daorepo.NasaRepository;
import com.openapi.nasa.entity.NasaApod;
import com.openapi.nasa.exceptionHandler.NasaNotFoundException;
import com.openapi.nasa.model.MarsRoverPhoto;
import com.openapi.nasa.response.MarsRoverPhotosResponse;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
public class NasaApiServiceImpl implements NasaApiService{
    // save nasa-apikey in a container //
    @Value("${nasa.api.key}")
    private String apiKey;
    // NASA's current official APOD JSON endpoint (replaces legacy api.nasa.gov/planetary/apod) //
    private String apiApodBasicUrl="https://science.nasa.gov/wp-json/wp/v2/apod-basic";

    // Working Mars Rover Photos mirror (replaces retired api.nasa.gov/mars-photos endpoint) //
    private String baseUrl="https://rovers.nebulum.one/api/v1/rovers/";
    private String fullUrl="/photos?earth_date=";





    // injecting ApodRepository and restTemplate //
    private NasaRepository theNasaRepository;
    private RestTemplate theRestTemplate;

    @Autowired
    public NasaApiServiceImpl(RestTemplate theRestTemplate, NasaRepository theNasaRepository) {
        this.theRestTemplate = theRestTemplate;
        this.theNasaRepository = theNasaRepository;
    }

    // Apod-Service Methods //
    @Override
    public NasaApod getAstronomyPictureOfTheDay() {
        JsonNode response = theRestTemplate.getForObject(apiApodBasicUrl, JsonNode.class);
        if (response == null || !response.isArray() || response.isEmpty()) {
            throw new NasaNotFoundException("No APOD data returned from NASA API");
        }
        JsonNode latest = response.get(0);
        String date = cleanText(latest.path("date").asText(""));
        String title = truncate(cleanText(latest.path("title").asText("")), 255);
        String explanation = cleanText(latest.path("explanation").asText(""));
        String copyright = cleanText(latest.path("copyright").asText(""));
        if (copyright.isEmpty()) {
            copyright = cleanText(latest.path("credit").asText("NASA"));
        }
        copyright = truncate(copyright.isEmpty() ? "NASA" : copyright, 255);
        String hdurl = truncate(latest.path("hdurl").asText(""), 255);
        String url = truncate(latest.path("url").asText(""), 255);
        if (url.isEmpty()) {
            url = hdurl;
        }
        if (hdurl.isEmpty()) {
            hdurl = url;
        }
        return new NasaApod(copyright, date, explanation, hdurl, title, url);
    }

    private String cleanText(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String text = input.replaceAll("(?i)<br\\s*/?>", " ")
                .replaceAll("<[^>]+>", "")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#039;", "'")
                .replace("&#39;", "'")
                .replace("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return text;
    }

    private String truncate(String input, int maxLength) {
        if (input == null) {
            return "";
        }
        return input.length() <= maxLength ? input : input.substring(0, maxLength - 3) + "...";
    }

    @Override
    public void deleteAllApods() {
        theNasaRepository.deleteAll();
    }

    @Override
    @Transactional
    public void save(NasaApod theNasaApod) {
        theNasaRepository.save(theNasaApod);
    }

    @Override
    public List<NasaApod> fetchAllApods() {
        List<NasaApod> apods= theNasaRepository.findAll();
        if(apods.isEmpty())
        {
            throw new NasaNotFoundException("No Apods Found. Try Adding Apod To The Database");
        }
        else {
            return apods;
        }
    }

    @Override
    public NasaApod findNasaApodById(Integer id) {
        Optional<NasaApod> result= theNasaRepository.findById(id);
        NasaApod foundNasaApod=null;
        if(result.isPresent())
        {
            foundNasaApod=result.get();
        }
        else {
            throw new NasaNotFoundException("No Apod Found With Id: "+id);
        }
        return foundNasaApod;
    }

    @Override
    @Transactional
    public void deleteNasaApodById(Integer id) {
        Optional<NasaApod> result= theNasaRepository.findById(id);
        NasaApod foundNasaApod=null;
        if(result.isPresent())
        {
            foundNasaApod=result.get();
        }
        else {
            throw new NasaNotFoundException("No Apod Found With Id: "+id);
        }
        theNasaRepository.deleteById(id);
    }

    @Override
    public List<NasaApod> fetchAllApodsMVC() {
        return theNasaRepository.findAll();
    }

    @Override
    public MarsRoverPhotosResponse getRoverPhotos(String roverType, String earthDate, String camera) {
        String apiUrl = baseUrl + roverType.toLowerCase() + fullUrl + earthDate;
        MarsRoverPhotosResponse response = theRestTemplate.getForObject(apiUrl, MarsRoverPhotosResponse.class);
        if (response == null || response.getMarsRoverPhotosList() == null || camera == null || camera.trim().isEmpty()) {
            return response;
        }
        String requested = camera.trim().toUpperCase();
        List<MarsRoverPhoto> filtered = new ArrayList<>();
        for (MarsRoverPhoto photo : response.getMarsRoverPhotosList()) {
            if (photo.getMarsRoverCamera() != null && photo.getMarsRoverCamera().getCameraType() != null) {
                String camName = photo.getMarsRoverCamera().getCameraType().toUpperCase();
                if (camName.equals(requested) || camName.startsWith(requested + "_") || camName.startsWith(requested)) {
                    filtered.add(photo);
                }
            }
        }
        return new MarsRoverPhotosResponse(filtered);
    }


}
