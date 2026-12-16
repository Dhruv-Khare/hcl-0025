import { Box, IconButton, Stack, Tooltip, Typography, alpha } from "@mui/material";
import {
  PushPin as PushPinIcon,
  PushPinOutlined as PushPinOutlinedIcon,
} from "@mui/icons-material";
import { memo } from "react";
import { lightBlue } from "../../contants/color";
import moment from "moment";
import { fileFormate } from "../../lib/features";
import RenderAttachment from "./RenderAttachment";
import { motion } from "framer-motion";

const MessageComponent = ({
  message,
  user,
  isPinned = false,
  isHighlighted = false,
  onTogglePin,
  registerRef,
}) => {
  const {
    id,
    _id,
    sender,
    content,
    attachments = [],
    attachements = [],
    createdAt,
    isSystemAlert = false,
  } = message;
  const messageId = id ?? _id;
  const attachmentList = attachments.length > 0 ? attachments : attachements;
  const sameSender =
    String(sender?.id ?? sender?._id) === String(user?.id ?? user?._id);
  const timeAgo = moment(createdAt).fromNow();
  const canPin = Boolean(onTogglePin && messageId && !isSystemAlert);

  return (
    <motion.div
      ref={registerRef}
      initial={{ opacity: 0, x: "-100%" }}
      whileInView={{ opacity: 1, x: 0 }}
      style={{
        alignSelf: sameSender ? "flex-end" : "flex-start",
        padding: "0.65rem 0.85rem",
        borderRadius: sameSender ? "14px 14px 4px 14px" : "14px 14px 14px 4px",
        width: "fit-content",
        maxWidth: "min(75%, 34rem)",
      }}
    >
      <Box
        sx={{
          position: "relative",
          color: sameSender ? "white" : "text.primary",
          bgcolor: sameSender ? "primary.main" : "background.paper",
          p: "0.65rem 0.85rem",
          borderRadius: sameSender ? "14px 14px 4px 14px" : "14px 14px 14px 4px",
          boxShadow: (theme) =>
            isHighlighted
              ? `0 0 0 3px ${theme.palette.warning.main}, 0 10px 28px rgba(0,0,0,0.22)`
              : theme.palette.mode === "light"
                ? "0 8px 24px rgba(15, 23, 42, 0.08)"
                : "0 8px 24px rgba(0, 0, 0, 0.24)",
          border: "1px solid",
          borderColor: isHighlighted
            ? "warning.main"
            : sameSender
              ? "transparent"
              : (theme) => alpha(theme.palette.text.secondary, 0.24),
          transition: "box-shadow 0.25s ease, border-color 0.25s ease",
          "&:hover .pin-action-btn": {
            opacity: 1,
          },
        }}
      >
        <Stack
          direction="row"
          alignItems="center"
          justifyContent="space-between"
          spacing={1}
        >
          {!sameSender ? (
            <Typography color={lightBlue} fontWeight="600" variant="caption">
              {sender?.name}
            </Typography>
          ) : (
            <span />
          )}

          {canPin && (
            <Tooltip title={isPinned ? "Unpin message" : "Pin message"}>
              <IconButton
                size="small"
                className="pin-action-btn"
                onClick={() => onTogglePin(messageId, isPinned)}
                sx={{
                  p: 0.25,
                  opacity: isPinned ? 1 : 0,
                  transition: "opacity 0.15s ease",
                  color: sameSender ? "rgba(255,255,255,0.85)" : "text.secondary",
                }}
              >
                {isPinned ? (
                  <PushPinIcon sx={{ fontSize: 15 }} />
                ) : (
                  <PushPinOutlinedIcon sx={{ fontSize: 15 }} />
                )}
              </IconButton>
            </Tooltip>
          )}
        </Stack>

        {content && (
          <Typography sx={{ wordBreak: "break-word" }}>{content}</Typography>
        )}

        {attachmentList.length > 0 &&
          attachmentList.map((attachment, index) => {
            const url = attachment.url;
            const file = fileFormate(url);
            return (
              <Box key={index}>
                <a href={url} target="_blank" download style={{ color: "inherit" }}>
                  {RenderAttachment(file, url)}
                </a>
              </Box>
            );
          })}

        <Typography
          variant="caption"
          sx={{ color: sameSender ? "rgba(255,255,255,0.72)" : "text.secondary" }}
        >
          {timeAgo}
        </Typography>
      </Box>
    </motion.div>
  );
};

export default memo(MessageComponent);
