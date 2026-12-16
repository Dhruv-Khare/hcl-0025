import {
  Box,
  Button,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Divider,
  IconButton,
  InputAdornment,
  List,
  ListItemButton,
  ListItemText,
  Stack,
  TextField,
  Typography,
} from "@mui/material";
import {
  Close as CloseIcon,
  Search as SearchIcon,
} from "@mui/icons-material";
import moment from "moment";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useLazySearchAllMessagesQuery } from "../../redux/api/api";

const SearchMessagesDialog = ({ open, onClose }) => {
  const navigate = useNavigate();
  const [query, setQuery] = useState("");
  const [triggerSearch, { data, isFetching }] = useLazySearchAllMessagesQuery();

  useEffect(() => {
    if (!open) return undefined;
    const trimmed = query.trim();
    if (!trimmed) return undefined;

    const timer = setTimeout(() => {
      triggerSearch({ q: trimmed, page: 1, limit: 20 });
    }, 400);

    return () => clearTimeout(timer);
  }, [open, query, triggerSearch]);

  const results = query.trim() ? data?.messages || [] : [];

  const handleSelectResult = (item) => {
    onClose();
    navigate(`/chat/${item.chatId}?jumpTo=${item.id}`);
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm">
      <DialogTitle
        sx={{
          display: "flex",
          alignItems: "center",
          justifyContent: "space-between",
        }}
      >
        Search Across Messages
        <IconButton size="small" onClick={onClose}>
          <CloseIcon />
        </IconButton>
      </DialogTitle>
      <DialogContent>
        <TextField
          autoFocus
          fullWidth
          size="small"
          placeholder="Search messages across all chats..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          sx={{ mb: 1.5, mt: 0.5 }}
          InputProps={{
            startAdornment: (
              <InputAdornment position="start">
                <SearchIcon fontSize="small" />
              </InputAdornment>
            ),
          }}
        />
        <Typography variant="caption" color="text.secondary" sx={{ display: "block", mb: 1 }}>
          Note: End-to-end encrypted direct-chat messages are searched locally inside each chat.
        </Typography>
        <Divider />

        {isFetching ? (
          <Typography variant="body2" color="text.secondary" sx={{ py: 3, textAlign: "center" }}>
            Searching...
          </Typography>
        ) : query.trim() && results.length === 0 ? (
          <Typography variant="body2" color="text.secondary" sx={{ py: 3, textAlign: "center" }}>
            No matching messages found.
          </Typography>
        ) : (
          <List sx={{ maxHeight: 340, overflow: "auto" }}>
            {results.map((item) => (
              <ListItemButton
                key={item.id}
                onClick={() => handleSelectResult(item)}
                sx={{ borderRadius: 1.5, mb: 0.5 }}
              >
                <ListItemText
                  primary={
                    <Stack direction="row" alignItems="center" spacing={1} flexWrap="wrap">
                      <Typography variant="subtitle2" fontWeight={700}>
                        {item.chatName}
                      </Typography>
                      <Chip
                        size="small"
                        label={item.groupChat ? "Group" : "Direct"}
                        variant="outlined"
                      />
                      <Typography variant="caption" color="text.secondary">
                        {item.sender?.name} · {moment(item.createdAt).fromNow()}
                      </Typography>
                    </Stack>
                  }
                  secondary={
                    <Box
                      component="span"
                      sx={{
                        display: "block",
                        mt: 0.25,
                        overflow: "hidden",
                        textOverflow: "ellipsis",
                        whiteSpace: "nowrap",
                      }}
                    >
                      {item.content}
                    </Box>
                  }
                />
              </ListItemButton>
            ))}
          </List>
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Close</Button>
      </DialogActions>
    </Dialog>
  );
};

export default SearchMessagesDialog;
