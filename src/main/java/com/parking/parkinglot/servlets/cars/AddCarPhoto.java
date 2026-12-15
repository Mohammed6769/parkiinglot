package com.parking.parkinglot.servlets.cars;

import com.parking.parkinglot.common.CarDto;
import com.parking.parkinglot.ejb.CarsBean;
import jakarta.annotation.security.DeclareRoles;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

@DeclareRoles({"WRITE_CARS"})
@ServletSecurity(value = @HttpConstraint(rolesAllowed = {"WRITE_CARS"}))
@MultipartConfig
@WebServlet(name = "AddCarPhoto", value = "/AddCarPhoto")
public class AddCarPhoto extends HttpServlet {

    // Only raster image types are accepted: the stored content type is later served back as-is by CarPhotos,
    // so accepting e.g. text/html or image/svg+xml would allow script injection.
    private static final Set<String> ALLOWED_TYPES = Set.of("image/png", "image/jpeg", "image/gif", "image/webp");

    @Inject
    CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long carId = Long.parseLong(request.getParameter("id"));
        if (!showForm(carId, request, response)) {
            return;
        }
        request.getRequestDispatcher("/WEB-INF/pages/cars/addCarPhoto.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long carId = Long.parseLong(request.getParameter("car_id"));

        Part filePart = request.getPart("file");
        String fileName = filePart.getSubmittedFileName();
        String fileType = filePart.getContentType();
        long fileSize = filePart.getSize();

        if (fileSize == 0 || fileType == null || !ALLOWED_TYPES.contains(fileType.toLowerCase())) {
            if (!showForm(carId, request, response)) {
                return;
            }
            request.setAttribute("message", "Please choose a PNG, JPEG, GIF or WEBP image.");
            request.getRequestDispatcher("/WEB-INF/pages/cars/addCarPhoto.jsp").forward(request, response);
            return;
        }

        byte[] fileContent;
        try (InputStream inputStream = filePart.getInputStream()) {
            fileContent = inputStream.readAllBytes();
        }

        carsBean.addPhotoToCar(carId, fileName, fileType, fileContent);
        response.sendRedirect(request.getContextPath() + "/Cars");
    }

    private boolean showForm(Long carId, HttpServletRequest request, HttpServletResponse response) throws IOException {
        CarDto car = carsBean.findById(carId);
        if (car == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Car not found");
            return false;
        }
        request.setAttribute("car", car);
        request.setAttribute("activePage", "Cars");
        return true;
    }
}
