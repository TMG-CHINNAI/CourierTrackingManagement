package com.demo.controller;

import com.demo.exceptions.CourierException;
import com.demo.model.*;
import com.demo.service.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/shipments/*")
public class ShipmentServlet extends HttpServlet {
  private static final long serialVersionUID = 1L;
  private final ShipmentService service = new ShipmentServiceImpl();
  private final UserService users = new UserServiceImpl();

  private boolean admin(HttpServletRequest r) {
    return "ADMIN".equals(r.getSession().getAttribute("role"));
  }

  private Integer owner(HttpServletRequest r) {
    return admin(r) ? null : (Integer) r.getSession().getAttribute("userId");
  }

  private int number(HttpServletRequest r, String key) {
    try {
      int x = Integer.parseInt(r.getParameter(key));
      if (x < 0 || (!"version".equals(key) && x == 0)) throw new NumberFormatException();
      return x;
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Invalid " + key + ".");
    }
  }

  private void view(HttpServletRequest r, HttpServletResponse p, String page)
      throws ServletException, IOException {
    r.getRequestDispatcher("/WEB-INF/views/" + page + ".jsp").forward(r, p);
  }

  private void error(HttpServletRequest r, HttpServletResponse p, int status, String message)
      throws ServletException, IOException {
    p.setStatus(status);
    r.setAttribute("error", message);
    view(r, p, "error");
  }

  private void form(HttpServletRequest r) throws CourierException {
    r.setAttribute("customers", users.getAllUsers());
    r.setAttribute("statuses", ShipmentServiceImpl.STATUSES);
  }

  @Override
  protected void doGet(HttpServletRequest r, HttpServletResponse p)
      throws ServletException, IOException {
    String a = r.getPathInfo();
    if (a == null || "/".equals(a)) a = "/dashboard";
    r.setAttribute("activePage", a);
    r.setAttribute("success", r.getSession().getAttribute("flash"));
    r.getSession().removeAttribute("flash");
    try {
      switch (a) {
        case "/dashboard":
          List<Shipment> all = service.list("", owner(r));
          r.setAttribute("total", all.size());
          r.setAttribute(
              "delivered", all.stream().filter(s -> "Delivered".equals(s.getStatus())).count());
          r.setAttribute(
              "active",
              all.stream()
                  .filter(s -> !List.of("Delivered", "Cancelled").contains(s.getStatus()))
                  .count());
          r.setAttribute(
              "cancelled", all.stream().filter(s -> "Cancelled".equals(s.getStatus())).count());
          view(r, p, "dashboard");
          break;
        case "/list":
          r.setAttribute("shipments", service.list(r.getParameter("q"), owner(r)));
          view(r, p, "shipment-list");
          break;
        case "/detail":
          int id = number(r, "id");
          r.setAttribute("shipment", service.get(id, owner(r)));
          r.setAttribute("events", service.history(id, owner(r)));
          view(r, p, "shipment-detail");
          break;
        case "/new":
        case "/edit":
          if (!admin(r)) {
            error(r, p, 403, "Only administrators can manage shipments.");
            return;
          }
          boolean edit = "/edit".equals(a);
          r.setAttribute("edit", edit);
          if (edit) r.setAttribute("shipment", service.get(number(r, "id"), null));
          form(r);
          view(r, p, "shipment-form");
          break;
        case "/users":
          if (!admin(r)) {
            error(r, p, 403, "Administrator access required.");
            return;
          }
          r.setAttribute("users", users.getAllUsers());
          view(r, p, "user-list");
          break;
        case "/profile":
          r.setAttribute(
              "user", users.getUserById((Integer) r.getSession().getAttribute("userId")));
          view(r, p, "profile");
          break;
        default:
          error(r, p, 404, "Page not found.");
      }
    } catch (NoSuchElementException e) {
      error(r, p, 404, e.getMessage());
    } catch (IllegalArgumentException e) {
      error(r, p, 400, e.getMessage());
    } catch (CourierException e) {
      log("Request failed", e);
      error(r, p, 503, e.getMessage());
    }
  }

  @Override
  protected void doPost(HttpServletRequest r, HttpServletResponse p)
      throws ServletException, IOException {
    if (!admin(r)) {
      error(r, p, 403, "Only administrators can manage shipments.");
      return;
    }
    String a = r.getPathInfo();
    boolean edit = "/update".equals(a);
    try {
      if ("/delete".equals(a)) {
        service.delete(number(r, "id"), number(r, "version"));
        r.getSession().setAttribute("flash", "Shipment and tracking history deleted.");
      } else if (edit || "/create".equals(a)) {
        Shipment s = new Shipment();
        if (edit) {
          s.setId(number(r, "id"));
          s.setVersion(number(r, "version"));
        }
        s.setCustomerId(number(r, "customerId"));
        s.setSenderName(r.getParameter("senderName"));
        s.setSenderPhone(r.getParameter("senderPhone"));
        s.setSenderAddress(r.getParameter("senderAddress"));
        s.setReceiverName(r.getParameter("receiverName"));
        s.setReceiverPhone(r.getParameter("receiverPhone"));
        s.setReceiverAddress(r.getParameter("receiverAddress"));
        s.setCurrentLocation(r.getParameter("currentLocation"));
        s.setStatus(r.getParameter("status"));
        try {
          s.setWeight(new BigDecimal(Objects.toString(r.getParameter("weight"), "")));
          s.setCharge(new BigDecimal(Objects.toString(r.getParameter("charge"), "")));
          s.setExpectedDate(LocalDate.parse(Objects.toString(r.getParameter("expectedDate"), "")));
        } catch (IllegalArgumentException | DateTimeException e) {
          throw new IllegalArgumentException("Enter valid weight, charge and delivery date.");
        }
        service.save(
            s, edit, (Integer) r.getSession().getAttribute("userId"), r.getParameter("note"));
        r.getSession()
            .setAttribute(
                "flash",
                edit
                    ? "Shipment updated."
                    : "Shipment booked. Tracking number: " + s.getTrackingNumber());
      } else {
        error(r, p, 404, "Page not found.");
        return;
      }
      p.sendRedirect(r.getContextPath() + "/shipments/list");
    } catch (ConcurrentModificationException e) {
      error(r, p, 409, e.getMessage());
    } catch (NoSuchElementException e) {
      error(r, p, 404, e.getMessage());
    } catch (IllegalArgumentException e) {
      if ("/delete".equals(a)) {
        error(r, p, 400, e.getMessage());
        return;
      }
      p.setStatus(400);
      r.setAttribute("error", e.getMessage());
      r.setAttribute("submitted", true);
      r.setAttribute("edit", edit);
      try {
        form(r);
        view(r, p, "shipment-form");
      } catch (CourierException x) {
        error(r, p, 503, x.getMessage());
      }
    } catch (CourierException e) {
      log("Save failed", e);
      error(r, p, 503, e.getMessage());
    }
  }
}
